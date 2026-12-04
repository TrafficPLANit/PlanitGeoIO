package org.goplanit.geoio.converter.intermodal;

import org.goplanit.converter.intermodal.IntermodalWriterSettings;
import org.goplanit.geoio.converter.network.GeometryNetworkWriterSettings;
import org.goplanit.geoio.converter.service.GeometryRoutedServicesWriterSettings;
import org.goplanit.geoio.converter.service.GeometryServiceNetworkWriterSettings;
import org.goplanit.geoio.converter.zoning.GeometryZoningWriterSettings;
import org.goplanit.geoio.util.GeoIoFormat;
import org.goplanit.geoio.util.GeoIoWriterSettings;
import org.goplanit.geoio.util.GeoIoWriterSettingsSchema;
import org.goplanit.utils.exceptions.ProblemsRunTimeException;
import org.goplanit.utils.misc.LoggingUtils;
import org.goplanit.utils.settings.SettingsSchema;
import org.goplanit.utils.settings.SettingsSource;
import org.goplanit.utils.settings.SettingsYamlLoader;
import org.goplanit.utils.settings.annotations.DelegatedToSyncedInternalSettingsKeys;
import org.goplanit.utils.settings.annotations.NestedSettingsKey;
import org.goplanit.utils.settings.annotations.SettingsHeader;
import org.goplanit.utils.settings.annotations.SettingsKeyLevel;
import org.goplanit.utils.settings.annotations.SettingsSection;

import java.util.List;
import java.util.logging.Logger;
import java.util.stream.Stream;

/**
 * Settings for Geometry (GIS) intermodal writer
 * <p>
 * Its settings file gives, at its top level, the keys every writer shares, applied to each of them, and in its section
 * {@code intermodal} each writer's own settings: a settings file relative to it, the keys of the writer's section, or
 * a list of both, applied in order, a later entry winning, such as
 * </p>
 * <pre>
 * planitGeoIoWriterSettings: 1
 * outputDirectory: out
 * format: SHAPE
 * intermodal:
 *   network:
 *     persistConjugateNetwork: true
 *   zoning: zoning.yaml
 * </pre>
 * <p>
 * A writer no key gives keeps its defaults but for the shared keys. Written out, it writes this one file when every
 * writer shares the values at the top level, otherwise its file and one file per writer next to it, named after its
 * own file followed by the key, such as {@code geoio_network.yaml} for {@code geoio.yaml}.
 * </p>
 *
 * @author markr
 *
 */
@SettingsHeader(key = "planitGeoIoWriterSettings", version = 1)
@SettingsSection(key = "intermodal", level = SettingsKeyLevel.STANDARD,
    description = "The settings of the writers held, each a settings file relative to this file, "
        + "its keys, or a list of both")
public class GeometryIntermodalWriterSettings extends IntermodalWriterSettings {

  /** logger to use */
  private static final Logger LOGGER = Logger.getLogger(GeometryIntermodalWriterSettings.class.getCanonicalName());

  /** the network settings to use */
  protected final GeometryNetworkWriterSettings networkSettings;
  
  /** the zoning settings to use */
  protected final GeometryZoningWriterSettings zoningSettings;

  /** the service network settings to use */
  protected final GeometryServiceNetworkWriterSettings serviceNetworkSettings;

  /** the routed services settings to use */
  protected final GeometryRoutedServicesWriterSettings routedServicesSettings;

  /**
   * {@inheritDoc}
   */
  @Override
  protected Stream<? extends GeoIoWriterSettings> streamNestedSettings() {
    return Stream.of(getNetworkSettings(), getZoningSettings(), getServiceNetworkSettings(),
        getRoutedServicesSettings());
  }

  /**
   * Intermodal writer settings made from settings files, such as
   * <pre>
   * planitGeoIoWriterSettings: 1
   * outputDirectory: out
   * intermodal:
   *   network:
   *     persistNodes: false
   * </pre>
   * <p>
   * The sources apply in order, a later one winning for a replacing key.
   * </p>
   *
   * @param sources in the order they apply
   * @return the settings
   * @throws ProblemsRunTimeException holding every problem found in the sources
   */
  public static GeometryIntermodalWriterSettings createFromYaml(List<SettingsSource> sources) {
    return new SettingsYamlLoader(GeoIoWriterSettingsSchema.SCHEMA, sources)
        .create(GeometryIntermodalWriterSettings.class);
  }

  /**
   * Default constructor
   */
  public GeometryIntermodalWriterSettings() {
    this( new GeometryNetworkWriterSettings(),
          new GeometryZoningWriterSettings(),
          new GeometryServiceNetworkWriterSettings(),
          new GeometryRoutedServicesWriterSettings());
  }
  
  /**
   * Constructor
   * 
   * @param outputDirectory to use
   * @param countryName to use
   */
  public GeometryIntermodalWriterSettings(final String outputDirectory, final String countryName) {
    this(
            new GeometryNetworkWriterSettings(outputDirectory, countryName),
            new GeometryZoningWriterSettings(outputDirectory, countryName),
            new GeometryServiceNetworkWriterSettings(outputDirectory, countryName),
            new GeometryRoutedServicesWriterSettings(outputDirectory, countryName));
  }      
  
  /**
   * Constructor
   * 
   * @param networkSettings to use
   * @param zoningSettings to use
   * @param serviceNetworkSettings to use
   * @param routedServicesSettings to use
   */
  public GeometryIntermodalWriterSettings(
          final GeometryNetworkWriterSettings networkSettings,
          final GeometryZoningWriterSettings zoningSettings,
          final GeometryServiceNetworkWriterSettings serviceNetworkSettings,
          final GeometryRoutedServicesWriterSettings routedServicesSettings) {
    this.networkSettings = networkSettings;
    this.zoningSettings = zoningSettings;
    this.serviceNetworkSettings = serviceNetworkSettings;
    this.routedServicesSettings = routedServicesSettings;
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public void logSettings(int level) {
    LOGGER.info(LoggingUtils.settingsHeader("Geometry Intermodal Writer Settings"));
    super.logSettings(level);
  }

  /**
   * Set the format every writer held writes in
   *
   * @param format to use
   */
  @DelegatedToSyncedInternalSettingsKeys("format")
  public void setFormat(GeoIoFormat format) {
    streamNestedSettings().forEach(nestedSettings -> nestedSettings.setFormat(format));
  }

  /** Collect zoning settings
   * 
   * @return zoning settings
   */
  @NestedSettingsKey(key = "zoning", level = SettingsKeyLevel.STANDARD,
      description = "The settings of the zoning writer: a settings file relative to this file, "
          + "its keys, or a list of both")
  public GeometryZoningWriterSettings getZoningSettings() {
    return zoningSettings;
  }

  /** Collect network settings
   * 
   * @return network settings
   */
  @NestedSettingsKey(key = "network", level = SettingsKeyLevel.STANDARD,
      description = "The settings of the network writer: a settings file relative to this file, "
          + "its keys, or a list of both")
  public  GeometryNetworkWriterSettings getNetworkSettings() {
    return networkSettings;
  }

  /** Collect service network settings
   *
   * @return service network settings
   */
  @NestedSettingsKey(key = "serviceNetwork", level = SettingsKeyLevel.UNCOMMON,
      description = "The settings of the service network writer: a settings file relative to this file, "
          + "its keys, or a list of both")
  public  GeometryServiceNetworkWriterSettings getServiceNetworkSettings() {
    return serviceNetworkSettings;
  }

  /** Collect routed services settings
   *
   * @return routed services settings
   */
  @NestedSettingsKey(key = "routedServices", level = SettingsKeyLevel.UNCOMMON,
      description = "The settings of the routed services writer: a settings file relative to this file, "
          + "its keys, or a list of both")
  public  GeometryRoutedServicesWriterSettings getRoutedServicesSettings() {
    return routedServicesSettings;
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public SettingsSchema getSettingsSchema() {
    return GeoIoWriterSettingsSchema.SCHEMA;
  }

}
