package org.goplanit.geoio.util;

import org.geotools.api.data.DataStore;
import org.geotools.api.feature.simple.SimpleFeature;
import org.geotools.api.filter.Filter;
import org.goplanit.utils.exceptions.PlanItRunTimeException;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Reads features from the files GeoIO reads and writes, shape files and GeoPackages
 * <p>
 * For example, the zones of a GeoPackage's table {@code sa2}, or of a shape file {@code sa2.shp}, read with
 * {@code readFeatures(format, file, "sa2", null)}. It is the one place GeoIO reads features from a file: the zoning
 * reader reads its zones through it, and tests read back what a writer wrote, where each output file holds one table,
 * named as the file without its extension.
 * </p>
 *
 * @author markr
 */
public final class GeoIoReaderUtils {

  /** static utility class, not to be instantiated */
  private GeoIoReaderUtils() {
  }

  /**
   * Path of the file that holds the given table
   *
   * @param outputDirectory the writer persisted to
   * @param tableName of the table, the file name without extension
   * @param format of the file
   * @return path of the file
   */
  public static Path createTablePath(Path outputDirectory, String tableName, GeoIoFormat format) {
    return outputDirectory.resolve(tableName + format.extension());
  }

  /**
   * Collect a Boolean attribute of a feature read back. A shapefile gives a Boolean, a GeoPackage stores it as an
   * integer, 1 for true.
   *
   * @param feature to collect from
   * @param attributeName of the Boolean attribute
   * @return value of the attribute
   */
  public static boolean getBooleanAttribute(SimpleFeature feature, String attributeName) {
    var value = feature.getAttribute(attributeName);
    if (value instanceof Number) {
      return ((Number) value).intValue() == 1;
    }
    return (Boolean) value;
  }

  /**
   * Read the features of one feature type of an existing file, such as the layer of a shape file or a table of a
   * GeoPackage, keeping those the filter accepts. The file is opened read only, apart from the data stores of the
   * writers, and closed before returning
   *
   * @param format of the file
   * @param file to read
   * @param typeName of the feature type to read: a GeoPackage table, or a shape file's name without its extension
   * @param filter of the features to keep, null to keep every feature
   * @return the features in the order they are stored, null when the file holds no feature type of that name
   */
  public static List<SimpleFeature> readFeatures(GeoIoFormat format, Path file, String typeName, Filter filter) {
    var fileLocation = file.toString();
    DataStore dataStore = null;
    try {
      dataStore = GeoIODataStoreManager.openDataStore(format, file, false);
      PlanItRunTimeException.throwIfNull(dataStore, "No data store found for %s", fileLocation);
      if (!Arrays.asList(dataStore.getTypeNames()).contains(typeName)) {
        return null;
      }

      var features = new ArrayList<SimpleFeature>();
      var featureSource = dataStore.getFeatureSource(typeName);
      try (var featureIterator = featureSource.getFeatures(filter == null ? Filter.INCLUDE : filter).features()) {
        while (featureIterator.hasNext()) {
          features.add(featureIterator.next());
        }
      }
      return features;
    } catch (IOException e) {
      throw new PlanItRunTimeException("Unable to read feature type %s from %s", e, typeName, fileLocation);
    } finally {
      if (dataStore != null) {
        dataStore.dispose();
      }
    }
  }

  /**
   * Read all features of one table a writer wrote. The data store is disposed of before returning.
   *
   * @param outputDirectory the writer persisted to
   * @param tableName of the table, the file name without extension
   * @param format of the file
   * @return features of the table in the order they are stored
   */
  public static List<SimpleFeature> readFeatures(Path outputDirectory, String tableName, GeoIoFormat format) {
    var tablePath = createTablePath(outputDirectory, tableName, format);
    PlanItRunTimeException.throwIf(!tablePath.toFile().exists(), "Output file %s does not exist", tablePath);
    var features = readFeatures(format, tablePath, tableName, null);
    PlanItRunTimeException.throwIfNull(features, "Output file %s holds no table %s", tablePath, tableName);
    return features;
  }
}
