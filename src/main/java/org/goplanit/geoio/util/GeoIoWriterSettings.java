package org.goplanit.geoio.util;

import org.goplanit.converter.ConverterWriterSettings;
import org.goplanit.converter.FileBasedConverterWriterSettings;
import org.goplanit.utils.misc.LoggingUtils;
import org.goplanit.utils.settings.annotations.SettingsKeyLevel;
import org.goplanit.utils.settings.annotations.SettingsRead;
import org.goplanit.utils.settings.annotations.SettingsWrite;
import org.goplanit.utils.settings.SettingsSchema;
import org.goplanit.utils.settings.YamlWriteSettingsSupport;
import org.goplanit.utils.settings.annotations.SettingsHeader;
import org.geotools.api.referencing.crs.CoordinateReferenceSystem;

import java.nio.file.Path;
import java.util.logging.Logger;

/**
 * Settings relevant for persisting in any Geo IO output format
 * <p>
 * Every GeoIO writer's settings extend these, so what every GeoIO settings file of a writer shares is given once:
 * the header of its files, {@code planitGeoIoWriterSettings: 1}, their layout ({@link GeoIoWriterSettingsSchema}) and
 * the format written, besides the output folder, country and destination coordinate reference system every file based
 * writer takes. These keys sit at the top level of a writer's file, its own keys in the section of its type.
 * </p>
 * 
 * @author markr
 *
 */
@SettingsHeader(key = "planitGeoIoWriterSettings", version = 1)
public class GeoIoWriterSettings extends FileBasedConverterWriterSettings implements ConverterWriterSettings,
    YamlWriteSettingsSupport {

  /** logger to use */
  private static final Logger LOGGER = Logger.getLogger(GeoIoWriterSettings.class.getCanonicalName());

  /** the format to write */
  private GeoIoFormat format = DEFAULT_FORMAT;

  /** default format to write */
  public static final GeoIoFormat DEFAULT_FORMAT = GeoIoFormat.GEOPACKAGE;

  /**
   * Default constructor
   */
  public GeoIoWriterSettings() {
    super();
  }

  /**
   * Constructor
   *
   *  @param outputPathDirectory to use
   */
  public GeoIoWriterSettings(final String outputPathDirectory) {
    super(outputPathDirectory);
  }

  /**
   * Constructor
   *
   * @param outputPathDirectory to use
   * @param countryName to use
   */
  public GeoIoWriterSettings(final String outputPathDirectory, final String countryName) {
    super(outputPathDirectory, countryName);
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public void logSettings(int level) {
    super.logSettings(level);
    LOGGER.info(LoggingUtils.settingsValue("GEO format", getFormat(), level));
  }

  /**
   * Reset content
   */
  public void reset() {
    super.reset();
    this.format = DEFAULT_FORMAT;
  }

  /**
   * format determining the type of file that is being generated
   *
   * @return file format
   */
  @SettingsRead(key = "format")
  public GeoIoFormat getFormat() {
    return format;
  }

  /**
   * Set the format to use
   *
   * @param format the format to use
   */
  @SettingsWrite(key = "format", level = SettingsKeyLevel.STANDARD,
      description = "The format of the files written")
  public void setFormat(GeoIoFormat format){
    this.format = format;
  }

  /**
   * Set the folder to write to, declared here so it sits at the top level of every writer's settings file
   *
   * @param outputDirectory to use
   */
  @Override
  @SettingsWrite(key = "outputDirectory", level = SettingsKeyLevel.STANDARD,
      description = FileBasedConverterWriterSettings.OUTPUT_DIRECTORY_DESCRIPTION)
  public void setOutputDirectory(Path outputDirectory) {
    super.setOutputDirectory(outputDirectory);
  }

  /**
   * Set the country written for, declared here so it sits at the top level of every writer's settings file
   *
   * @param countryName to use
   */
  @Override
  @SettingsWrite(key = "country", level = SettingsKeyLevel.STANDARD,
      description = FileBasedConverterWriterSettings.COUNTRY_DESCRIPTION)
  public void setCountry(String countryName) {
    super.setCountry(countryName);
  }

  /**
   * Set the coordinate reference system to write in, declared here so it sits at the top level of every writer's
   * settings file
   *
   * @param destinationCoordinateReferenceSystem to use
   */
  @Override
  @SettingsWrite(key = "destinationCrs", level = SettingsKeyLevel.STANDARD,
      description = FileBasedConverterWriterSettings.DESTINATION_CRS_DESCRIPTION)
  public void setDestinationCoordinateReferenceSystem(CoordinateReferenceSystem destinationCoordinateReferenceSystem) {
    super.setDestinationCoordinateReferenceSystem(destinationCoordinateReferenceSystem);
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public SettingsSchema getSettingsSchema() {
    return GeoIoWriterSettingsSchema.SCHEMA;
  }
    
}
