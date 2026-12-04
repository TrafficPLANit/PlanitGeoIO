package org.goplanit.geoio.converter.zoning;

import org.geotools.api.feature.simple.SimpleFeature;
import org.geotools.api.feature.simple.SimpleFeatureType;
import org.goplanit.converter.CrsReaderImpl;
import org.goplanit.converter.zoning.ZoningReader;
import org.goplanit.geoio.util.GeoIoFormat;
import org.goplanit.geoio.util.GeoIoReaderUtils;
import org.goplanit.network.MacroscopicNetwork;
import org.goplanit.utils.exceptions.PlanItRunTimeException;
import org.goplanit.utils.geo.PlanitJtsUtils;
import org.goplanit.utils.geo.PlanitSimpleFeatureUtils;
import org.goplanit.utils.id.IdMapperType;
import org.goplanit.utils.misc.UrlUtils;
import org.goplanit.utils.zoning.OdZone;
import org.goplanit.utils.zoning.Zone;
import org.goplanit.zoning.Zoning;
import org.locationtech.jts.geom.Geometry;
import org.locationtech.jts.geom.MultiPolygon;
import org.locationtech.jts.geom.Polygon;

import java.util.ArrayList;
import java.util.List;
import java.util.logging.Logger;

/**
 * Parse a zoning from a shape file or GeoPackage, giving each zone its geometry and an id taken from an id field. The
 * id can relate activities to a location area.
 * <p>
 * It exists so that zones drawn in GIS, such as travel zones or statistical areas, become PLANit OD zones that demands
 * can be read onto. Each feature of the layer named, filtered as the settings say, becomes one OD zone, its id field
 * giving the zone's XML or external id. For example, the layer {@code tz21_combined} of a travel zones shape file,
 * with id field {@code tz21_code}, gives one zone per travel zone. A feature without an id makes no zone.
 * </p>
 * TODO: parses only OD zones and their outer geometry (no points, nor centroids)
 *
 * @author markr
 *
 */
public class GeometryZoningReader extends CrsReaderImpl<Zoning> implements ZoningReader {

  /** the logger */
  private static final Logger LOGGER = Logger.getLogger(GeometryZoningReader.class.getCanonicalName());

  /** the settings the user can configure for parsing the zones */
  private final GeometryZoningReaderSettings zoningReaderSettings;

  /** reference network to use */
  private final MacroscopicNetwork referenceNetwork;

  // references

  /** zoning to populate */
  private Zoning zoningToPopulate;

  /**
   * Extract OD zones from chosen gis layer
   *
   * @param type type of features in layer
   * @param zoneFeatures the layer to extract from
   */
  private void extractOdZonesFromGisLayer(SimpleFeatureType type, List<SimpleFeature> zoneFeatures) {

    if(!PlanitSimpleFeatureUtils.hasGeometryType(type, Polygon.class, MultiPolygon.class)){
      LOGGER.warning("Expected polygon-like feature type for zoning layer, but not found, abort");
    }

    var zoneIdMapperType = getSettings().getIdMapperType();

    int missingZoneIdFieldCounter = 0;
    for(var zoneFeature : zoneFeatures){
      /* a zone feature without an id is ignored before any zone is made of it */
      String zoneSourceId =
          PlanitSimpleFeatureUtils.readAsNormalizedString(zoneFeature, getSettings().getZoneIdField());
      if(zoneSourceId == null){
        if(missingZoneIdFieldCounter < 10){
          LOGGER.severe("Found zone feature with missing zone Id field, ignored");
        }else if(missingZoneIdFieldCounter == 10){
          LOGGER.severe("Stopping logging on zone features with missing zone Id field, auto-ignoring all");
        }
        ++missingZoneIdFieldCounter;
        continue;
      }

      /* ZONE */
      final OdZone zone = zoningToPopulate.getOdZones().getFactory().registerNew();
      zone.setIdsFromSourceId(zoneSourceId, zoneIdMapperType);

      if (zoneFeature.getDefaultGeometry() instanceof Geometry) {
        var geometry = (Geometry) zoneFeature.getDefaultGeometry();
        if(geometry instanceof Polygon){
          if(!PlanitJtsUtils.isClosed2D(((Polygon)geometry))){
            LOGGER.warning(String.format("Found unclosed geometry for zone (%s), auto-closing",
                zone.getIdsAsString()));
            geometry = PlanitJtsUtils.makeClosed2D(((Polygon)geometry));
          }
        }else if (geometry instanceof MultiPolygon) {
          var multiPoly = (MultiPolygon) geometry;
          var polishedPolygons = new ArrayList<Polygon>();
          boolean modified = false;
          for (int i = 0; i < multiPoly.getNumGeometries(); i++) {
            var poly = (Polygon) multiPoly.getGeometryN(i);
            if (!PlanitJtsUtils.isClosed2D(poly)) {
              LOGGER.warning(String.format("Found unclosed MultiPolygon member for zone (%s), auto-closing",
                  zone.getIdsAsString()));
              poly = PlanitJtsUtils.makeClosed2D(poly);
              modified = true;
            }
            polishedPolygons.add(poly);
          }
          if (modified) {
            geometry = PlanitJtsUtils.createMultiPolygon(polishedPolygons.toArray(new Polygon[0]));
          }
        }
        zone.setGeometry(geometry);

      }else{
        LOGGER.warning(String.format(
            "Expect Zone (%s) to have a geometry, but found none, created without geometry", zone.getIdsAsString()));
      }

      registerBySourceId(OdZone.getOdZoneIdClass(), zone);
    }


  }

  /**
   * Conduct the parsing
   */
  private void readOdZonesFromInput() {

    // parse raw geometries of the layer, from a shape file or a GeoPackage
    var localInputSource = UrlUtils.asLocalPathOrThrow(
        getSettings().getInputSource(), "Zones are read from a local file only, not from %s");
    var format = GeoIoFormat.findByExtensionOf(localInputSource);
    PlanItRunTimeException.throwIfNull(format,
        "Zones are read from a shape file or GeoPackage only, not from %s", localInputSource);

    final String layerName = getSettings().getZoneLayerName() ;

    var zoneFeatures =
        GeoIoReaderUtils.readFeatures(format, localInputSource, layerName, getSettings().getGisFilter());
    if(zoneFeatures == null || zoneFeatures.isEmpty()){
      LOGGER.warning(String.format("Given layer (%s) does not exist or is empty, abort", layerName));
      return;
    }

    // convert each to a zone based on settings
    extractOdZonesFromGisLayer(zoneFeatures.get(0).getFeatureType(), zoneFeatures);
  }

  /**
   * Zones parsed but still in original Crs, transform in bulk to destination Crs
   */
  private void transformToDestinationCrs() {
    if(getDestinationCrsTransformer() != null){
      // use native support instead of embedded transformer in reader
      zoningToPopulate.setCoordinateReferenceSystem(getSettings().getSourceCrs());
      zoningToPopulate.transform(getDestinationCoordinateReferenceSystem());
    }else if(zoningToPopulate.getCoordinateReferenceSystem() == null){
      // map CRS from parser onto the PLANit Crs as there is no transformation applied
      zoningToPopulate.setCoordinateReferenceSystem(getSettings().getSourceCrs());
    }
  }

  /**
   * Log some information about this reader's configuration
   */
  private void logInfo() {
    getSettings().logSettings();
  }

  /**
   * Log stats from parsing
   */
  private void logParsingStats() {
    LOGGER.info("----------- Parsing stats -------------------");
    LOGGER.info(String.format("%-40s: %s", "Parsed number of (OD) zones",
        zoningToPopulate.getOdZones().size()));
    LOGGER.info(String.format("%-40s: %s", "Parsed number of (transfer) zones",
        zoningToPopulate.getTransferZones().size()));
    LOGGER.info(String.format("%-40s: %s", "Parsed number of transfer zone groups",
        zoningToPopulate.getTransferZoneGroups().size()));
    LOGGER.info(String.format("%-40s: %s", "Parsed number of OD connectoids",
        zoningToPopulate.getOdConnectoids().size()));
    LOGGER.info(String.format("%-40s: %s", "Parsed number of transfer connectoids",
        zoningToPopulate.getTransferConnectoids().size()));
  }

  /**
   * Verify the settings hold what reading needs: the source coordinate reference system, the input source, the layer
   * name and the zone id field, and an id mapper other than the PLANit id. Throws otherwise
   */
  private void validateSettings() {
    PlanItRunTimeException.throwIfNull(getSettings().getSourceCrs(),
        "Input CRS not set for geo zoning reader, unable to proceed");
    PlanItRunTimeException.throwIfNull(getSettings().getInputSource(),
        "Input source not set for geo zoning reader, unable to proceed");
    PlanItRunTimeException.throwIfNull(getSettings().getZoneLayerName(),
        "Layer name of input source not set, unable to proceed");
    PlanItRunTimeException.throwIfNull(getSettings().getZoneIdField(),
        "Zone id field of layer in Input source not set for geo zoning reader, unable to proceed");
    PlanItRunTimeException.throwIf(getSettings().getIdMapperType().equals(IdMapperType.ID),
        "Cannot map ids to PLANit internal id, supporting only XML or EXTERNAL mapping currently");
  }

  /**
   * initialise the id trackers and populate them,
   * so we can lay indices on the source id as well for quick lookups
   *
   */
  private void initialiseIdTrackers() {
    if(getSettings().getIdMapperType().equals(IdMapperType.XML)) {
      initialiseSourceIdMap(OdZone.getOdZoneIdClass(), Zone::getXmlId);
      getSourceIdContainer(OdZone.getOdZoneIdClass()).addAll(zoningToPopulate.getOdZones());
    }else if(getSettings().getIdMapperType().equals(IdMapperType.EXTERNAL_ID)){
      initialiseSourceIdMap(OdZone.getOdZoneIdClass(), Zone::getExternalId);
      getSourceIdContainer(OdZone.getOdZoneIdClass()).addAll(zoningToPopulate.getOdZones());
    }
  }

  /**
   * Validate settings
   */
  protected void validate(){
    PlanItRunTimeException.throwIfNull(getReferenceNetwork(),
        "Reference network not set, unable to proceed");
  }

  /**
   * Constructor
   *
   * @param settings to use
   * @param referenceNetwork can be a dummy, but PLANit require a chain and id hierarchy
   * @param zoningToPopulate zoning to populate
   */
  protected GeometryZoningReader(
      GeometryZoningReaderSettings settings,
      MacroscopicNetwork referenceNetwork,
      Zoning zoningToPopulate){
    super();
    this.zoningReaderSettings = settings;
    this.referenceNetwork = referenceNetwork;
    this.zoningToPopulate = zoningToPopulate;
  }


  /**
   * Parse the input source and convert it into a PLANit Zoning instance given the configuration options
   * that have been set
   *
   * @return macroscopic zoning that has been parsed
   */
  @Override
  public Zoning read() {

    validate();
    validateSettings();

    logInfo();

    initialiseIdTrackers();

    if(getReferenceNetwork().isEmpty()){
      getReferenceNetwork().setCoordinateReferenceSystem(getSettings().getSourceCrs());
    }
    prepareCoordinateReferenceSystem(
        getSettings().getSourceCrs(),
        getReferenceNetwork().getCoordinateReferenceSystem(),
        null,
        true);

    readOdZonesFromInput();

    transformToDestinationCrs();

    /* log stats */
    logParsingStats();

    /* return parsed zoning */
    return this.zoningToPopulate;
  }



  /**
   * {@inheritDoc}
   */
  @Override
  public void reset() {
    /* free memory */
  }

  /**
   * Collect the settings which can be used to configure the reader
   *
   * @return the settings
   */
  @Override
  public GeometryZoningReaderSettings getSettings() {
    return zoningReaderSettings;
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public MacroscopicNetwork getReferenceNetwork(){
    return referenceNetwork;
  }

}
