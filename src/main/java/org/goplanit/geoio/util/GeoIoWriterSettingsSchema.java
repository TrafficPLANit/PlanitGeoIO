package org.goplanit.geoio.util;

import org.goplanit.geoio.converter.intermodal.GeometryIntermodalWriterSettings;
import org.goplanit.geoio.converter.network.GeometryNetworkWriterSettings;
import org.goplanit.geoio.converter.service.GeometryRoutedServicesWriterSettings;
import org.goplanit.geoio.converter.service.GeometryServiceNetworkWriterSettings;
import org.goplanit.geoio.converter.zoning.GeometryZoningWriterSettings;
import org.goplanit.utils.settings.SettingsSchema;

/**
 * The layout of the GeoIO writer settings sources: the keys every writer shares at the top level, then the section of
 * the writer's own type, or the section {@code intermodal} giving the settings of each writer the intermodal
 * writer holds
 * <p>
 * For example, a network writer's source and an intermodal writer's source naming it, the zoning writer's
 * keys inline:
 * </p>
 * <pre>
 * planitGeoIoWriterSettings: 1
 * outputDirectory: out
 * format: SHAPE
 * network:
 *   persistLinks: false
 *
 * planitGeoIoWriterSettings: 1
 * outputDirectory: out
 * intermodal:
 *   network: network_writer.yaml
 *   zoning:
 *     persistVirtualNetwork: false
 * </pre>
 * <p>
 * The keys every writer shares, on {@link GeoIoWriterSettings}, sit at the top level, so one source of those keys
 * alone serves every writer; a writer's own keys sit in its section. The schema lists the sections, one class each,
 * which extend the class giving the header or, for the intermodal writer, lie outside it, so it lives apart from that
 * class.
 * </p>
 *
 * @author markr
 */
public final class GeoIoWriterSettingsSchema {

  /** Not instantiable, everything is static */
  private GeoIoWriterSettingsSchema() {
  }

  /** the schema of every GeoIO writer settings source */
  public static final SettingsSchema SCHEMA = new SettingsSchema(GeometryNetworkWriterSettings.class,
      GeometryZoningWriterSettings.class, GeometryServiceNetworkWriterSettings.class,
      GeometryRoutedServicesWriterSettings.class, GeometryIntermodalWriterSettings.class);
}
