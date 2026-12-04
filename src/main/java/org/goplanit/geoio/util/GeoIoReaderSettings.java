package org.goplanit.geoio.util;

import java.net.URL;

import org.goplanit.converter.FileBasedConverterReaderSettings;
import org.goplanit.utils.settings.SettingsSchema;
import org.goplanit.utils.settings.YamlWriteSettingsSupport;
import org.goplanit.utils.settings.annotations.SettingsHeader;
import org.goplanit.utils.settings.annotations.SettingsKeyLevel;
import org.goplanit.utils.settings.annotations.SettingsWrite;

/**
 * Settings every GeoIO reader shares
 * <p>
 * Every GeoIO reader's settings extend these, so what every settings file of a GeoIO reader shares is given once:
 * the header of its files, {@code planitGeoIoReaderSettings: 1}, their layout ({@link GeoIoReaderSettingsSchema})
 * and the file read, at the top level, a reader's own keys sitting in the section of its type, for example
 * </p>
 * <pre>
 * planitGeoIoReaderSettings: 1
 * inputSource: sa2.shp
 * zoning:
 *   sourceCrs: EPSG:4283
 *   zoneLayerName: sa2
 * </pre>
 * <p>
 * It mirrors {@link GeoIoWriterSettings}, which does the same for the GeoIO writers.
 * </p>
 *
 * @author markr
 */
@SettingsHeader(key = "planitGeoIoReaderSettings", version = 1)
public abstract class GeoIoReaderSettings extends FileBasedConverterReaderSettings
    implements YamlWriteSettingsSupport {

  /** Constructor, without an input source */
  protected GeoIoReaderSettings() {
    super();
  }

  /**
   * Set the input source, the key described for GeoIO and declared here so it sits at the top level of every reader's
   * settings file
   *
   * @param inputSource to read
   */
  @Override
  @SettingsWrite(key = "inputSource", level = SettingsKeyLevel.STANDARD, description = "The shape file or GeoPackage " +
      "to read, as a path relative to this settings file or a URL")
  public void setInputSource(final URL inputSource) {
    super.setInputSource(inputSource);
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public SettingsSchema getSettingsSchema() {
    return GeoIoReaderSettingsSchema.SCHEMA;
  }
}
