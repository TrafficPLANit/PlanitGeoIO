package org.goplanit.geoio.util;

import org.goplanit.utils.geo.PlanitGeoDataStoreUtils;
import org.goplanit.utils.misc.FileUtils;

import java.nio.file.Path;
import java.util.Arrays;

/**
 * supported formats as aprt of PLANit GeoIo converters
 */
public enum GeoIoFormat {

  /** shape file format, one file per table */
  SHAPE (PlanitGeoDataStoreUtils.SHAPE_FILE_EXTENSION),
  /** GeoPackage format */
  GEOPACKAGE(PlanitGeoDataStoreUtils.GEOPACKAGE_EXTENSION);

  /** file extension of the format, with its dot */
  private final String extension;

  /**
   * Constructor
   * @param extension file extension of the format
   */
  GeoIoFormat(String extension){
    this.extension = extension;
  }

  /**
   * The format of a file by its extension, such as GEOPACKAGE for {@code zones.gpkg}, the case of the extension
   * ignored
   *
   * @param file to find the format of
   * @return the format, null when no format has the file's extension
   */
  public static GeoIoFormat findByExtensionOf(Path file) {
    var fileExtension = "." + FileUtils.getExtension(file.getFileName().toString());
    return Arrays.stream(values())
        .filter(format -> format.extension().equalsIgnoreCase(fileExtension))
        .findFirst()
        .orElse(null);
  }

  /**
   * The file extension of the format, with its dot, e.g. ".gpkg"
   *
   * @return file extension
   */
  public String extension(){
    return extension;
  }
}
