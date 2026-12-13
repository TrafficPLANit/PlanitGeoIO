package org.goplanit.geoio.util;

import org.geotools.api.feature.simple.SimpleFeatureType;
import org.geotools.api.referencing.operation.MathTransform;
import org.geotools.data.DataUtilities;
import org.goplanit.converter.idmapping.*;
import org.goplanit.geoio.converter.network.featurecontext.PlanitConjugateLinkSegmentFeatureTypeContext;
import org.goplanit.geoio.converter.network.featurecontext.PlanitIntersectionMovementFeatureTypeContext;
import org.goplanit.geoio.converter.network.featurecontext.PlanitIntersectionNodesFeatureTypeContext;
import org.goplanit.geoio.converter.network.featurecontext.PlanitIntersectionSegmentFeatureTypeContext;
import org.goplanit.geoio.converter.network.featurecontext.PlanitLinkFeatureTypeContext;
import org.goplanit.geoio.converter.network.featurecontext.PlanitMacroscopicLinkSegmentFeatureTypeContext;
import org.goplanit.geoio.converter.network.featurecontext.PlanitNodeFeatureTypeContext;
import org.goplanit.geoio.converter.service.featurecontext.PlanitRoutedServiceFeatureTypeContext;
import org.goplanit.geoio.converter.service.featurecontext.PlanitServiceLegFeatureTypeContext;
import org.goplanit.geoio.converter.service.featurecontext.PlanitServiceLegSegmentFeatureTypeContext;
import org.goplanit.geoio.converter.service.featurecontext.PlanitServiceNodeFeatureTypeContext;
import org.goplanit.geoio.converter.zoning.featurecontext.*;
import org.goplanit.utils.exceptions.PlanItRunTimeException;
import org.goplanit.utils.graph.directed.BannedTurn;
import org.goplanit.utils.id.ManagedId;
import org.goplanit.utils.misc.Pair;
import org.goplanit.utils.misc.StringUtils;
import org.goplanit.utils.mode.Mode;
import org.goplanit.utils.network.layer.MacroscopicNetworkLayer;
import org.goplanit.utils.network.layer.ServiceNetworkLayer;
import org.goplanit.utils.network.layer.UntypedDirectedGraphLayer;
import org.goplanit.utils.network.layer.macroscopic.intersection.Intersections;
import org.goplanit.utils.network.layer.physical.LinkSegment;
import org.goplanit.utils.network.layer.physical.UntypedPhysicalLayer;
import org.goplanit.utils.zoning.OdZone;
import org.goplanit.utils.zoning.TransferZone;
import org.goplanit.utils.zoning.Zone;
import org.locationtech.jts.geom.Geometry;
import org.geotools.api.referencing.crs.CoordinateReferenceSystem;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.logging.Logger;
import java.util.stream.Collectors;

/**
 * Utility class that builds feature types for supported PLANit entities per layer and chosen destination CRS that
 * the GeoIO writer supports
 *
 * @author markr
 */
public final class GeoIoFeatureTypeBuilder {

  /**
   * Default constructor
   */
  public GeoIoFeatureTypeBuilder() {
  }

  /** the logger to use */
  private static final Logger LOGGER = Logger.getLogger(GeoIoFeatureTypeBuilder.class.getCanonicalName());

  /** delimiter for separating attribute key from its type within each feature */
  private static final String FEATURE_KEY_VALUE_DELIMITER = ":";

  /** delimiter for separating between attribute value pairs within each feature */
  private static final String FEATURE_DELIMITER = ",";


  /**
   * Construct  feature type string based on the provided context information
   *
   * @param featureTypeContext to extract feature type information from
   * @param destinationCoordinateReferenceSystem destination CRS
   * @return created feature type string representative for this PLANit entity
   */
  private static String createFeatureTypeStringFromContext(
          PlanitEntityFeatureTypeContext<?> featureTypeContext,
          CoordinateReferenceSystem destinationCoordinateReferenceSystem) {

    String sridAddendum = createFeatureGeometrySridAddendum(destinationCoordinateReferenceSystem);

    StringBuilder sb = new StringBuilder();
    featureTypeContext.getAttributeDescription().forEach(e -> {
      sb.append(String.join(FEATURE_KEY_VALUE_DELIMITER, e.first(), e.second()));
      sb.append(FEATURE_DELIMITER);
    });
    /* now append the SRID addendum, assuming the feature ends with the geometry */
    sb.deleteCharAt(sb.length()-1);
    sb.append(sridAddendum);
    return sb.toString();
  }

  /**
   * Create the addendum to each geometry entry to signify its srid based on the chosen destination CRS
   *
   * @param destinationCoordinateReferenceSystem destination CRS to use
   * @return Srid addencum string, e.g., srid=_code_ if found, otherwise empty string
   */
  protected static String createFeatureGeometrySridAddendum(
      CoordinateReferenceSystem destinationCoordinateReferenceSystem){
    String sridCodeAddendum = "";
    if(destinationCoordinateReferenceSystem == null){
      LOGGER.warning("Destination CRS null, ignoring attaching it to PLANit feature types");
      return sridCodeAddendum;
    }

    var identifiers = destinationCoordinateReferenceSystem.getIdentifiers();
    if(identifiers == null || identifiers.isEmpty()){
      LOGGER.warning(String.format("No identifiers to extract EPSG/SRID from Destination CRS %s," +
              " ignoring attaching it to PLANit feature types", destinationCoordinateReferenceSystem.getName()));
    }else{
      sridCodeAddendum = ":srid="+identifiers.stream().findFirst().get().getCode();
    }
    return sridCodeAddendum;
  }

  /**
   * Construct all PLANit entities that have an associated GIS feature context containing the information require for
   * persistence
   *
   * @param primaryIdMapper to use for id conversion when persisting
   * @param layer used for these features
   * @param destinationCrsTransformer to use (may be null)
   * @return available network entity feature context information
   */
  public static Set<PlanitEntityFeatureTypeContext<? extends ManagedId>> createNetworkLayerFeatureContexts(
          NetworkIdMapper primaryIdMapper,
          UntypedPhysicalLayer<?, ?, ?> layer,
          final MathTransform destinationCrsTransformer){
    return Set.of(
            /* nodes */
            PlanitNodeFeatureTypeContext.create(
                primaryIdMapper.getVertexIdMapper(), destinationCrsTransformer),
            /* links */
            PlanitLinkFeatureTypeContext.create(
                primaryIdMapper.getLinkIdMapper(), primaryIdMapper.getVertexIdMapper(), destinationCrsTransformer),
            /* link segments (macroscopic) */
            PlanitMacroscopicLinkSegmentFeatureTypeContext.create(
                primaryIdMapper, layer.getSupportedModes(), destinationCrsTransformer),
            /* link segments (conjugate) */
            PlanitConjugateLinkSegmentFeatureTypeContext.create(
                    primaryIdMapper, layer.getSupportedModes(), destinationCrsTransformer));
  }

  /**
   * Construct the GIS feature context containing the information required for persistence of intersections
   *
   * @param networkIdMapper to use for id conversion of intersections, their member nodes and segments
   * @param destinationCrsTransformer to use (may be null)
   * @return intersection feature context
   */
  public static PlanitIntersectionNodesFeatureTypeContext createIntersectionNodesFeatureContext(
      NetworkIdMapper networkIdMapper, final MathTransform destinationCrsTransformer){
    return PlanitIntersectionNodesFeatureTypeContext.create(networkIdMapper, destinationCrsTransformer);
  }

  /**
   * Construct the GIS feature context containing the information required for persistence of the approach and
   * internal segments of intersections
   *
   * @param networkIdMapper to use for id conversion of intersections, link segments and nodes
   * @param intersections the segments belong to
   * @param bansByApproachSegment banned turns per approach segment, by identity
   * @param destinationCrsTransformer to use (may be null)
   * @return intersection segment feature context
   */
  public static PlanitIntersectionSegmentFeatureTypeContext createIntersectionSegmentFeatureContext(
      NetworkIdMapper networkIdMapper,
      Intersections intersections,
      Map<LinkSegment, List<BannedTurn>> bansByApproachSegment,
      final MathTransform destinationCrsTransformer){
    return PlanitIntersectionSegmentFeatureTypeContext.create(
        networkIdMapper, intersections, bansByApproachSegment, destinationCrsTransformer);
  }

  /**
   * Construct the GIS feature context containing the information required for persistence of the movements of spatial
   * intersections
   *
   * @param networkIdMapper to use for id conversion of intersections, movements, link segments and modes
   * @param networkLayer the movements are on
   * @param geometryThroughInternalSegments true for a geometry through the internal segments passed, false for only the
   *                                        from and to segment
   * @param destinationCrsTransformer to use (may be null)
   * @return intersection movement feature context
   */
  public static PlanitIntersectionMovementFeatureTypeContext createIntersectionMovementFeatureContext(
      NetworkIdMapper networkIdMapper,
      MacroscopicNetworkLayer networkLayer,
      boolean geometryThroughInternalSegments,
      final MathTransform destinationCrsTransformer){
    return PlanitIntersectionMovementFeatureTypeContext.create(
        networkIdMapper, networkLayer, geometryThroughInternalSegments, destinationCrsTransformer);
  }

  /**
   * Construct all PLANit entities that have an associated GIS feature context containing the information required for
   * persistence
   *
   * @param primaryIdMapper  to use for id conversion when persisting
   * @param layer            used for these features
   * @param networkIdMappers used for parent ids related to the physical network
   * @param destinationCrsTransformer to use (may be null)
   * @return available service network entity feature context information
   */
  public static Set<PlanitEntityFeatureTypeContext<? extends ManagedId>> createServiceNetworkLayerFeatureContexts(
      ServiceNetworkIdMapper primaryIdMapper,
      ServiceNetworkLayer layer,
      NetworkIdMapper networkIdMappers,
      final MathTransform destinationCrsTransformer) {
    return Set.of(
        /* service nodes */
        PlanitServiceNodeFeatureTypeContext.create(
            primaryIdMapper.getServiceNodeIdMapper(), networkIdMappers.getVertexIdMapper(), destinationCrsTransformer),
        /* legs */
        PlanitServiceLegFeatureTypeContext.create(
            primaryIdMapper.getServiceLegIdMapper(),
                primaryIdMapper.getServiceNodeIdMapper(),
                destinationCrsTransformer),
        /* leg segments */
        PlanitServiceLegSegmentFeatureTypeContext.create(
            primaryIdMapper, networkIdMappers, destinationCrsTransformer));
  }

  /**
   * Construct GIS feature context containing the information required for persistence of the given zone class and geometry type
   *
   * @param <T> the type of geometry
   * @param <Z> the type of zone
   * @param primaryIdMapper  to use for id conversion when persisting
   * @param zoneClazz class signature of the zone
   * @param geometryType to apply
   * @param destinationCrsTransformer to use (may be null)
   * @return available service network entity feature context information
   */
  public static <Z extends Zone, T extends Geometry> PlanitZoneFeatureTypeContext<Z, T> createZoningZoneFeatureContext(
      ZoningIdMapper primaryIdMapper,
      Class<Z> zoneClazz, Class<T> geometryType,
      final MathTransform destinationCrsTransformer) {
    if (zoneClazz.equals(OdZone.getOdZoneIdClass())) {
      return (PlanitZoneFeatureTypeContext<Z, T>)
          PlanitOdZoneFeatureTypeContext.create(
              primaryIdMapper.getOdZoneIdMapper(), geometryType, destinationCrsTransformer);
    }
    if (zoneClazz.equals(TransferZone.class)) {
      return (PlanitZoneFeatureTypeContext<Z, T>)
          PlanitTransferZoneFeatureTypeContext.create(
              primaryIdMapper.getTransferZoneIdMapper(), geometryType, destinationCrsTransformer);
    }
    PlanItRunTimeException.throwNew("Zone type %s not yet added as supported Zone type, please add, aborting",
            zoneClazz.getCanonicalName());
    return null;
  }

  /**
   * Construct GIS feature contexts containing the information required for persistence of all Zoning entities
   * (except the zone's which are serviced via {@link #createZoningZoneFeatureContext(ZoningIdMapper, Class, Class, MathTransform)} because they
   * have geometry dependent contexts.
   *
   * @param primaryIdMapper  to use for id conversion when persisting
   * @param networkIdMappers used for parent ids related to the physical network
   * @param destinationCrsTransformer to use (may be null)
   * @return available zoning entity feature context information
   */
  public static Set<PlanitEntityFeatureTypeContext<? extends ManagedId>> createZoningFeatureContexts(
      ZoningIdMapper primaryIdMapper,
      NetworkIdMapper networkIdMappers,
      final MathTransform destinationCrsTransformer) {
    return Set.of(
        /* undirected connectoids */
        PlanitUndirectedConnectoidFeatureTypeContext.create(
            primaryIdMapper, networkIdMappers, destinationCrsTransformer),
        /* directed connectoids */
        PlanitDirectedConnectoidFeatureTypeContext.create(
            primaryIdMapper,networkIdMappers, destinationCrsTransformer));
  }

  /**
   * Construct GIS feature contexts containing the information required for persistence of all virtual network entities
   *
   * @param primaryIdMapper  to use for id conversion when persisting
   * @param destinationCrsTransformer to use (may be null)
   * @return available virtual network entity feature context information
   */
  public static Set<PlanitEntityFeatureTypeContext<? extends ManagedId>> createVirtualNetworkFeatureContexts(
      VirtualNetworkIdMapper primaryIdMapper,
      final MathTransform destinationCrsTransformer) {
    return Set.of(
        /* connectoid edge */
        PlanitConnectoidEdgeFeatureTypeContext.create(primaryIdMapper, destinationCrsTransformer),
        /* connectoid segments */
        PlanitConnectoidSegmentFeatureTypeContext.create(primaryIdMapper, destinationCrsTransformer));
  }

  /**
   * Construct all PLANit entities that have an associated GIS feature context containing the information required for
   * persistence (for routed services entities).
   *
   * @param primaryIdMapper  to use for id conversion when persisting
   * @param layerMode mode of the routed services with this mode to persist
   * @param serviceNetworkIdMapper used for parent ids related to the service network
   * @param destinationCrsTransformer to use (may be null)
   * @return available routed services entity feature context information
   */
  public static Set<PlanitEntityFeatureTypeContext<? extends ManagedId>> createRoutedServicesLayerFeatureContexts(
      RoutedServicesIdMapper primaryIdMapper,
      Mode layerMode,
      ServiceNetworkIdMapper serviceNetworkIdMapper,
      final MathTransform destinationCrsTransformer) {
    return Set.of(
        /* connectoid edge */
        PlanitRoutedServiceFeatureTypeContext.create(primaryIdMapper, destinationCrsTransformer));
        // todo trip (schedule and frequency)
  }

  /**
   * Initialise the simple feature types of all supported features of the given physical network layer. Each feature's
   * schema name is made by {@link #createFeatureTypeSchemaName(UntypedDirectedGraphLayer, Function, String)}. When
   * registering a feature type on a datastore and then retrieving its feature writer, use that method to get the same
   * schema name, so the correct registered schema is retrieved
   *
   * @param layerFeatures                    write the provided supported features for the layer
   * @param layer                                to create the simple features for
   * @param destinationCoordinateReferenceSystem to use
   * @param planitEntityBaseFileNames            to use which gets prefixed with layer information and post fixed
   *                                             with extension
   * @param layerPrefixProducer                  function that provides a prefix to each layer created feature type's
   *                                             name (may be null)
   * @return the feature types that have been created by physical network layer and all supported PLANit entities
   */
  public static List<Pair<SimpleFeatureType, PlanitEntityFeatureTypeContext<? extends ManagedId>>>
  createSimpleFeatureTypesByLayer(
          Set<PlanitEntityFeatureTypeContext<? extends ManagedId>> layerFeatures,
          UntypedDirectedGraphLayer<?,?,?> layer,
          CoordinateReferenceSystem destinationCoordinateReferenceSystem,
          Map<Class<?>, String> planitEntityBaseFileNames,
          Function<UntypedDirectedGraphLayer<?,?,?>, String> layerPrefixProducer){

    /* track the created/registered feature types for their respective PLANit entity class */
    final var simpleFeatureTypes =
            new ArrayList<Pair<SimpleFeatureType, PlanitEntityFeatureTypeContext<? extends ManagedId>>>();

    try {
      for (var featureContext : layerFeatures){

        /* take description  and convert to single string */
        String simpleFeatureTypeString =
                createFeatureTypeStringFromContext(featureContext, destinationCoordinateReferenceSystem);

        /* create layer aware feature type schema name corresponding to the file name */
        String layerPrefixedSchemaName = createFeatureTypeSchemaName(
                layer, layerPrefixProducer, planitEntityBaseFileNames.get(featureContext.getPlanitEntityClass()));

        /* execute creation of the type */
        var featureType = DataUtilities.createType(layerPrefixedSchemaName, simpleFeatureTypeString);
        simpleFeatureTypes.add(Pair.of(featureType, featureContext));
      }

    }catch(Exception e){
      LOGGER.severe(e.getMessage());
      throw new PlanItRunTimeException("Unable to initialise Simple Feature types for %s",
              GeoIoFeatureTypeBuilder.class.getCanonicalName());
    }

    return simpleFeatureTypes;
  }

  /**
   * Initialise all known supported simple feature types for the given contexts.
   * When registering on a datastore and then retrieving a feature writer for this feature, make sure to use the same schema name
   * as provided here
   *
   * @param features                    write the provided supported features for the layer
   * @param destinationCoordinateReferenceSystem to use
   * @param planitEntitySchemaNames            to use for the feature
   * @return the feature types that have been created for each context
   */
  public static List<Pair<SimpleFeatureType, PlanitEntityFeatureTypeContext<? extends ManagedId>>>
  createSimpleFeatureTypes(
      Set<PlanitEntityFeatureTypeContext<? extends ManagedId>> features,
      CoordinateReferenceSystem destinationCoordinateReferenceSystem,
      Map<Class<?>, String> planitEntitySchemaNames){

    /* track the created/registered feature types for their respective PLANit entity class */
    final var simpleFeatureTypes =
            new ArrayList<Pair<SimpleFeatureType, PlanitEntityFeatureTypeContext<? extends ManagedId>>>();

    try {
      for (var featureContext : features){

        /* take description  and convert to single string */
        String simpleFeatureTypeString = createFeatureTypeStringFromContext(
            featureContext, destinationCoordinateReferenceSystem);

        /* create feature type schema name corresponding to the file name */
        String schemaName = planitEntitySchemaNames.get(featureContext.getPlanitEntityClass());

        /* execute creation of the type */
        var featureType = DataUtilities.createType(schemaName, simpleFeatureTypeString);
        simpleFeatureTypes.add(Pair.of(featureType, featureContext));
      }

    }catch(Exception e){
      LOGGER.severe(e.getMessage());
      throw new PlanItRunTimeException("Unable to initialise Simple Feature types for %s",
          planitEntitySchemaNames.keySet().stream().map(Class::getSimpleName).collect(
                  Collectors.joining(",")));
    }

    return simpleFeatureTypes;
  }

  /**
   * Create a simple feature for feature context provided
   *
   * @param featureContext                        create feature for the given context
   * @param destinationCoordinateReferenceSystem  to use
   * @param planitEntityFileName                  the file name to use for the feature
   * @return the feature type that has been created
   */
  public static SimpleFeatureType createSimpleFeatureType(
      PlanitEntityFeatureTypeContext<?> featureContext,
      CoordinateReferenceSystem destinationCoordinateReferenceSystem,
      String planitEntityFileName){

    try {
        /* take description  and convert to single string */
        String simpleFeatureTypeString =
            createFeatureTypeStringFromContext(featureContext, destinationCoordinateReferenceSystem);

        /* execute creation of the type */
        return DataUtilities.createType(planitEntityFileName, simpleFeatureTypeString);

    }catch(Exception e){
      LOGGER.severe(e.getMessage());
      throw new PlanItRunTimeException("Unable to initialise Simple Feature types for %s",
              featureContext.getPlanitEntityClass());
    }
  }

  /**
   * Construct consistent file path (with file name) based on desired output file name and settings configuration, taking the
   * current layer into account
   *
   * @param directedGraphLayer this applies to
   * @param layerPrefixProducer to use to convert layer into a prefix
   * @param baseFileName to combine with
   * @return created featureTypeSchemaName
   */
  public static String createFeatureTypeSchemaName(
          UntypedDirectedGraphLayer<?,?,?> directedGraphLayer,
          Function<UntypedDirectedGraphLayer<?,?,?>, String> layerPrefixProducer,
          String baseFileName){
    String layerPrefix = (layerPrefixProducer!= null ? layerPrefixProducer.apply(directedGraphLayer) : "");
    if(StringUtils.isNullOrBlank(layerPrefix)){
      LOGGER.warning("IGNORE: Layer prefix for PLANit feature is null or blank, this shouldn't happen");
      return null;
    }
    if(StringUtils.isNullOrBlank(baseFileName)){
      LOGGER.warning(String.format("IGNORE: Feature name not provided for PLANit entity in layer (%s) " +
              "feature schema, this shouldn't happen", layerPrefix));
      return null;
    }
    return String.join("_", layerPrefix, baseFileName);
  }

}
