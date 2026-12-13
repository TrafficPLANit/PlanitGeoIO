package org.goplanit.geoio.converter;

import org.geotools.api.data.DataStore;
import org.geotools.api.data.Transaction;
import org.geotools.api.feature.simple.SimpleFeatureType;
import org.geotools.data.DefaultTransaction;
import org.goplanit.converter.CrsWriterImpl;
import org.goplanit.geoio.util.*;
import org.goplanit.utils.id.IdMapperType;
import org.goplanit.geoio.converter.network.GeometryNetworkWriterSettings;
import org.goplanit.utils.exceptions.PlanItRunTimeException;
import org.goplanit.utils.id.ExternalIdAble;
import org.goplanit.utils.id.ManagedId;
import org.goplanit.utils.locale.CountryNames;
import org.goplanit.utils.misc.Pair;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.logging.Logger;
import java.util.stream.Collectors;

/**
 * Writer to persist a PLANit network to disk in a geometry centric format such as Shape files. Id mapping default is
 * set to XML ids by default
 * 
 * @param <T> type of PLANit entity to write
 * @author markr
 *
 */
public abstract class GeometryIoWriter<T> extends CrsWriterImpl<T> implements AutoCloseable {

  /** the logger to use */
  private static final Logger LOGGER = Logger.getLogger(GeometryIoWriter.class.getCanonicalName());

  /** writer settings to use */
  private final GeoIoWriterSettings settings;

  /**
   * Given the feature contexts for the available GIS features, find the one where the context matches a given
   * PLANit entity class
   *
   * @param <F> underlying feature type
   * @param planitEntityClass to find entry for
   * @param geoFeatureTypesByPlanitEntity available entries to search in
   * @return found entry or throw run time exception
   */
  @SuppressWarnings("unchecked")
  protected <F extends ManagedId> Pair<SimpleFeatureType, PlanitEntityFeatureTypeContext<F>>
  findFeaturePairForPlanitEntity(
          Class<F> planitEntityClass,
          List<Pair<SimpleFeatureType, PlanitEntityFeatureTypeContext<? extends ManagedId>>> geoFeatureTypesByPlanitEntity) {

    // orElsethrow is playing hardball. It does not like cast to final type,
    // instead do partially, put in variable, and then cast afterwards
    var result =  (Pair<SimpleFeatureType, ? extends PlanitEntityFeatureTypeContext<? extends ManagedId>>)
            geoFeatureTypesByPlanitEntity.stream().filter(
                    p -> p.second().getPlanitEntityClass().equals(planitEntityClass)).findFirst().orElseThrow(() ->
                    new PlanItRunTimeException(
                            "No feature information found for %s, available: [%s]", planitEntityClass.getName(),
                            geoFeatureTypesByPlanitEntity.stream().map(
                                    p -> p.second().getPlanitEntityClass().getName()).collect(
                                            Collectors.joining(","))));
    return (Pair<SimpleFeatureType, PlanitEntityFeatureTypeContext<F>>) result;
  }

  /** find feature and context based on the class present in context
   *
   * @param <TT> the type of geometry
   * @param clazz to find feature for
   * @param geoFeatureTypes to find from
   * @return found entry, null if not present
   */
  protected <TT extends ExternalIdAble> Pair<SimpleFeatureType, PlanitEntityFeatureTypeContext<TT>> findFeature(
      Class<TT> clazz,
      Map<SimpleFeatureType, PlanitEntityFeatureTypeContext<? extends ExternalIdAble>> geoFeatureTypes) {
    var result = geoFeatureTypes.entrySet().stream().filter(
        e -> e.getValue().getPlanitEntityClass().equals(clazz)).findFirst();
    return result.isPresent() ?
        Pair.of(result.get().getKey(), (PlanitEntityFeatureTypeContext<TT>) result.get().getValue()) : Pair.empty();
  }

  /**
   * Writer the geometry layer with the PLANit entities available in the container. A layer without entities gets no
   * file, since an empty file only takes up space
   *
   * @param <TT> type of entity written as a feature, a PLANit entity or a row derived from one
   * @param featureType to use
   * @param planitEntityFeatureContext the context to convert instances to features
   * @param loggingPrefix to use
   * @param fullOutputPath of the file to persist in, its data store is created only when there is an entity to write
   * @param featureSchemaName the feature lives under on the datastore
   * @param planitEntities container to persist
   * @throws PlanItRunTimeException when persisting fails, after the transaction is rolled back
   */
  protected <TT> void writeGeometryLayerForEntity(
          SimpleFeatureType featureType,
          PlanitEntityFeatureTypeContext<TT> planitEntityFeatureContext,
          String loggingPrefix,
          Path fullOutputPath,
          String featureSchemaName,
          Iterable<? extends TT> planitEntities) {

    if(!planitEntities.iterator().hasNext()){
      LOGGER.info(String.format("%s Nothing to persist for %s, no file written", loggingPrefix, featureSchemaName));
      return;
    }

    /* data store, e.g., underlying shape file(s) */
    DataStore entityDataStore = findDataStore(fullOutputPath);

    /* place feature on data store */
    GeoIODataStoreManager.registerFeatureOnDataStore(entityDataStore, featureType);
    var geometryDescriptor =
            DataStoreUtils.getDataStoreGeometryAttributeDescriptor(entityDataStore, featureSchemaName);

    Transaction transaction = new DefaultTransaction("create");
    try {
      try (var featureWriter = entityDataStore.getFeatureWriterAppend(featureSchemaName, transaction)) {
        for(var planitEntity : planitEntities){
          var entityFeature = featureWriter.next();
          var attributeConversions = planitEntityFeatureContext.getAttributeDescription();
          for(var attributeConversion : attributeConversions) {

            if(attributeConversion.first().equals(planitEntityFeatureContext.getDefaultGeometryAttributeKey())) {
              /* geometry attribute */
              entityFeature.setAttribute(geometryDescriptor, attributeConversion.third().apply(planitEntity));
            }else{
              /* regular attribute */
              entityFeature.setAttribute(attributeConversion.first(), attributeConversion.third().apply(planitEntity));
            }
          }
          featureWriter.write();
        }
      }
      transaction.commit();
    }catch (Exception e){
      LOGGER.severe(String.format(
          "Error occurred when persisting an attribute for a PLANit entity for schema %s",
          featureSchemaName));
      LOGGER.severe((e.getMessage()));
      try {
        transaction.rollback();
      } catch (IOException rollbackEx) {
        e.addSuppressed(rollbackEx);
      }
      throw new PlanItRunTimeException("Unable to write geometry layer for schema %s", e, featureSchemaName);
    }finally{
      try {
        transaction.close();
      } catch (IOException closeEx) {
        // Log or handle this, but don't let it mask the original error
        System.err.println("Warning: Failed to close transaction: " + closeEx.getMessage());
      }
    }
  }

  /** {@link #writeGeometryLayerForEntity(SimpleFeatureType, PlanitEntityFeatureTypeContext, String, Path, String, Iterable)}
   *
   * @param featureType to write
   * @param planitEntityFeatureContext contextual information on feature type
   * @param fullOutputPath of the file to persist in, its data store is created only when there is an entity to write
   * @param featureSchemaName to use
   * @param planitEntities to persist
   * @param <TT> type of entity written as a feature, a PLANit entity or a row derived from one
   */
  protected <TT> void writeGeometryLayerForEntity(
          SimpleFeatureType featureType,
          PlanitEntityFeatureTypeContext<TT> planitEntityFeatureContext,
          Path fullOutputPath,
          String featureSchemaName,
          Iterable<TT> planitEntities) {

    writeGeometryLayerForEntity(
            featureType, planitEntityFeatureContext,"", fullOutputPath, featureSchemaName, planitEntities);
  }

  /**
   * Find data store of the output file, if not present, create it and register it on GeoIODataStoreManager. Each
   * output file has its own data store.
   *
   * @param fullOutputPath of the output file to store results in
   * @return dataStore to use
   */
  protected DataStore findDataStore(Path fullOutputPath){
    return GeoIODataStoreManager.findOrCreateDataStoreToWrite(getSettings().getFormat(), fullOutputPath);
  }

  /** Constructor
   *
   */
  protected GeometryIoWriter() {
    this(".", CountryNames.GLOBAL);
  }

  /** Constructor
   *
   * @param networkPath to persist network on
   */
  protected GeometryIoWriter(String networkPath) {
    this(networkPath, CountryNames.GLOBAL);
  }

  /** Constructor
   *
   * @param networkPath to persist network on
   * @param countryName to optimise projection for (if available, otherwise ignore)
   */
  protected GeometryIoWriter(String networkPath, String countryName) {
    this(new GeometryNetworkWriterSettings(networkPath, countryName));
  }

  /** Constructor
   *
   * @param settings to use
   */
  protected GeometryIoWriter(GeoIoWriterSettings settings){
    super(IdMapperType.XML);
    this.settings = settings;
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public void reset() {
    GeoIODataStoreManager.reset();
  }

  /**
   * Release any writer-owned datastore resources.
   */
  @Override
  public void close() {
    reset();
  }
  
  // GETTERS/SETTERS
  
  /**
   * {@inheritDoc}
   */
  @Override
  public GeoIoWriterSettings getSettings(){
    return settings;
  }

}
