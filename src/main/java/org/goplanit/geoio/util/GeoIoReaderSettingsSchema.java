package org.goplanit.geoio.util;

import org.goplanit.geoio.converter.zoning.GeometryZoningReaderSettings;
import org.goplanit.utils.settings.SettingsSchema;

/**
 * The layout of the GeoIO reader settings sources: the keys every reader shares at the top level, then the section
 * of the reader's own type
 * <p>
 * For example, a zoning reader's source:
 * </p>
 * <pre>
 * planitGeoIoReaderSettings: 1
 * inputSource: sa2.shp
 * zoning:
 *   sourceCrs: EPSG:4283
 *   zoneLayerName: sa2
 *   zoneIdField: SA2_CODE
 * </pre>
 * <p>
 * The keys every reader shares, on {@link GeoIoReaderSettings}, sit at the top level; a reader's own keys sit in its
 * section. The schema lists the sections, one class each, which extend the class giving the header, so it lives
 * apart from that class.
 * </p>
 *
 * @author markr
 */
public final class GeoIoReaderSettingsSchema {

  /** Not instantiable, everything is static */
  private GeoIoReaderSettingsSchema() {
  }

  /** the schema of every GeoIO reader settings source */
  public static final SettingsSchema SCHEMA = new SettingsSchema(GeometryZoningReaderSettings.class);
}
