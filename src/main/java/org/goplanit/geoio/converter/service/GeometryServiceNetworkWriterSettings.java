package org.goplanit.geoio.converter.service;

import org.goplanit.converter.ConverterWriterSettings;
import org.goplanit.geoio.util.GeoIoLayeredWriterSettings;
import org.goplanit.geoio.util.GeoIoWriterSettingsSchema;
import org.goplanit.utils.exceptions.ProblemsRunTimeException;
import org.goplanit.utils.misc.LoggingUtils;
import org.goplanit.utils.settings.SettingsSource;
import org.goplanit.utils.settings.SettingsYamlLoader;
import org.goplanit.utils.settings.annotations.SettingsKeyLevel;
import org.goplanit.utils.settings.annotations.SettingsRead;
import org.goplanit.utils.settings.annotations.SettingsWrite;
import org.goplanit.utils.settings.annotations.SettingsSection;

import java.util.List;
import java.util.logging.Logger;

/**
 * Settings relevant for persisting the PLANit network in any Geo IO output format
 * 
 * @author markr
 *
 */
@SettingsSection(key = "serviceNetwork", level = SettingsKeyLevel.STANDARD,
    description = "The settings of writing the service network")
public class GeometryServiceNetworkWriterSettings extends GeoIoLayeredWriterSettings
    implements ConverterWriterSettings {

  /** logger to use */
  private static final Logger LOGGER = Logger.getLogger(GeometryServiceNetworkWriterSettings.class.getCanonicalName());

  /** service legs file name to use */
  private String serviceLegsFileName = DEFAULT_SERVICE_LEGS_FILE_NAME;

  /** service leg segments file name to use */
  private String serviceLegSegmentsFileName = DEFAULT_SERVICE_LEGSEGMENTS_FILE_NAME;

  /** service nodes file name to use */
  private String serviceNodesFileName = DEFAULT_SERVICE_NODES_FILE_NAME;

  /** flag indicating whether to persist legs or not */
  private boolean persistServiceLegs = DEFAULT_PERSIST_SERVICE_LEGS;

  /** flag indicating whether to persist service leg segments or not */
  private boolean persistServiceLegSegments = DEFAULT_PERSIST_SERVICE_LEGSEGMENTS;

  /** flag indicating whether to persist service nodes or not */
  private boolean persistServiceNodes = DEFAULT_PERSIST_SERVICE_NODES;

  /** default links file name to use (without extension)*/
  public static final String DEFAULT_SERVICE_LEGS_FILE_NAME = "planit_service_legs";

  /** default link segments file name to use (without extension)*/
  public static final String DEFAULT_SERVICE_LEGSEGMENTS_FILE_NAME = "planit_service_legsegments";

  /** default nodes file name to use (without extension) */
  public static final String DEFAULT_SERVICE_NODES_FILE_NAME = "planit_service_nodes";

  /** default persist links flag value */
  public static final boolean DEFAULT_PERSIST_SERVICE_LEGS = true;

  /** default persist link segments flag value */
  public static final boolean DEFAULT_PERSIST_SERVICE_LEGSEGMENTS = true;


  /** default persist nodes flag value */
  public static final boolean DEFAULT_PERSIST_SERVICE_NODES = true;

  /**
   * Service network writer settings made from settings files, such as
   * <pre>
   * planitGeoIoWriterSettings: 1
   * outputDirectory: out
   * serviceNetwork:
   *   persistServiceNodes: false
   * </pre>
   * <p>
   * The sources apply in order, a later one winning for a replacing key.
   * </p>
   *
   * @param sources in the order they apply
   * @return the settings
   * @throws ProblemsRunTimeException holding every problem found in the sources
   */
  public static GeometryServiceNetworkWriterSettings createFromYaml(List<SettingsSource> sources) {
    return new SettingsYamlLoader(GeoIoWriterSettingsSchema.SCHEMA, sources)
        .create(GeometryServiceNetworkWriterSettings.class);
  }

  /**
   * Default constructor
   */
  public GeometryServiceNetworkWriterSettings() {
    super();
  }

  /**
   * Constructor
   *
   *  @param outputPathDirectory to use
   */
  public GeometryServiceNetworkWriterSettings(final String outputPathDirectory) {
    super(outputPathDirectory);
  }

  /**
   * Constructor
   *
   * @param outputPathDirectory to use
   * @param countryName to use
   */
  public GeometryServiceNetworkWriterSettings(final String outputPathDirectory, final String countryName) {
    super(outputPathDirectory, countryName);
  }

  /**
   * Gets the service legs file name.
   *
   * @return the service legs file name (without extension)
   */
  @SettingsRead(key = "serviceLegsFileName")
  public String getServiceLegsFileName() {
    return serviceLegsFileName;
  }

  /**
   * Sets the service legs file name.
   *
   * @param serviceLegsFileName the file name to set (without extension)
   */
  @SettingsWrite(key = "serviceLegsFileName", level = SettingsKeyLevel.UNCOMMON,
      description = "The name of the file of the service legs, without its extension")
  public void setServiceLegsFileName(String serviceLegsFileName) {
    this.serviceLegsFileName = serviceLegsFileName;
  }

  /**
   * Gets the service leg segments file name.
   *
   * @return the service leg segments file name (without extension)
   */
  @SettingsRead(key = "serviceLegSegmentsFileName")
  public String getServiceLegSegmentsFileName() {
    return serviceLegSegmentsFileName;
  }

  /**
   * Sets the service leg segments file name.
   *
   * @param serviceLegSegmentsFileName the file name to set (without extension)
   */
  @SettingsWrite(key = "serviceLegSegmentsFileName", level = SettingsKeyLevel.UNCOMMON,
      description = "The name of the file of the service leg segments, without its extension")
  public void setServiceLegSegmentsFileName(String serviceLegSegmentsFileName) {
    this.serviceLegSegmentsFileName = serviceLegSegmentsFileName;
  }

  /**
   * Gets the service nodes file name.
   *
   * @return the service nodes file name (without extension)
   */
  @SettingsRead(key = "serviceNodesFileName")
  public String getServiceNodesFileName() {
    return serviceNodesFileName;
  }

  /**
   * Sets the service nodes file name.
   *
   * @param serviceNodesFileName the file name to set (without extension)
   */
  @SettingsWrite(key = "serviceNodesFileName", level = SettingsKeyLevel.UNCOMMON,
      description = "The name of the file of the service nodes, without its extension")
  public void setServiceNodesFileName(String serviceNodesFileName) {
    this.serviceNodesFileName = serviceNodesFileName;
  }

  /**
   * Sets whether to persist service legs.
   *
   * @param persistServiceLegs true to persist service legs, false otherwise
   */
  @SettingsWrite(key = "persistServiceLegs", level = SettingsKeyLevel.STANDARD,
      description = "Write the service legs")
  public void setPersistServiceLegs(boolean persistServiceLegs) {
    this.persistServiceLegs = persistServiceLegs;
  }

  /**
   * Indicates whether service legs should be persisted.
   *
   * @return true if service legs are set to be persisted, false otherwise
   */
  @SettingsRead(key = "persistServiceLegs")
  public boolean isPersistServiceLegs() {
    return persistServiceLegs;
  }

  /**
   * Sets whether to persist service leg segments.
   *
   * @param persistServiceLegSegments true to persist service leg segments, false otherwise
   */
  @SettingsWrite(key = "persistServiceLegSegments", level = SettingsKeyLevel.STANDARD,
      description = "Write the service leg segments")
  public void setPersistServiceLegSegments(boolean persistServiceLegSegments) {
    this.persistServiceLegSegments = persistServiceLegSegments;
  }

  /**
   * Indicates whether service leg segments should be persisted.
   *
   * @return true if service leg segments are set to be persisted, false otherwise
   */
  @SettingsRead(key = "persistServiceLegSegments")
  public boolean isPersistServiceLegSegments() {
    return persistServiceLegSegments;
  }

  /**
   * Indicates whether service nodes should be persisted.
   *
   * @return true if service nodes are set to be persisted, false otherwise
   */
  @SettingsRead(key = "persistServiceNodes")
  public boolean isPersistServiceNodes() {
    return persistServiceNodes;
  }

  /**
   * Sets whether to persist service nodes.
   *
   * @param persistServiceNodes true to persist service nodes, false otherwise
   */
  @SettingsWrite(key = "persistServiceNodes", level = SettingsKeyLevel.STANDARD,
      description = "Write the service nodes")
  public void setPersistServiceNodes(boolean persistServiceNodes) {
    this.persistServiceNodes = persistServiceNodes;
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public void logSettings(int level) {
    LOGGER.info(LoggingUtils.settingsHeader("Geometry Service Network Writer Settings"));
    super.logSettings(level);
    LOGGER.info(LoggingUtils.settingsValue("Persist service nodes", isPersistServiceNodes(), level));
    LOGGER.info(LoggingUtils.settingsValue("Persist service legs", isPersistServiceLegs(), level));
    LOGGER.info(LoggingUtils.settingsValue("Persist service leg segments", isPersistServiceLegSegments(), level));
    LOGGER.info(LoggingUtils.settingsValue("Service nodes file name", getServiceNodesFileName(), level));
    LOGGER.info(LoggingUtils.settingsValue("Service legs file name", getServiceLegsFileName(), level));
    LOGGER.info(LoggingUtils.settingsValue("Service leg segments file name", getServiceLegSegmentsFileName(), level));
  }

  /**
   * Reset content
   */
  public void reset() {
    super.reset();
    this.serviceLegsFileName = DEFAULT_SERVICE_LEGS_FILE_NAME;
    this.serviceLegSegmentsFileName = DEFAULT_SERVICE_LEGSEGMENTS_FILE_NAME;
    this.serviceNodesFileName = DEFAULT_SERVICE_NODES_FILE_NAME;
    this.persistServiceLegs = DEFAULT_PERSIST_SERVICE_LEGS;
    this.persistServiceLegSegments = DEFAULT_PERSIST_SERVICE_LEGSEGMENTS;
    this.persistServiceNodes = DEFAULT_PERSIST_SERVICE_NODES;
  }

}
