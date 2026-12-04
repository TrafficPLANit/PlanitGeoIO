package org.goplanit.geoio.converter.zoning;

import org.goplanit.converter.ConverterWriterSettings;
import org.goplanit.geoio.util.GeoIoWriterSettings;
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
 * Settings relevant for persisting the PLANit zoning in any Geo IO output format
 * 
 * @author markr
 *
 */
@SettingsSection(key = "zoning", level = SettingsKeyLevel.STANDARD, description = "The settings of writing the zoning")
public class GeometryZoningWriterSettings extends GeoIoWriterSettings implements ConverterWriterSettings {

  /** logger to use */
  private static final Logger LOGGER = Logger.getLogger(GeometryZoningWriterSettings.class.getCanonicalName());

  /** od zones file name to use (without extension) */
  private String odZonesFileName = DEFAULT_OD_ZONES_FILE_NAME;

  /** od connectoids file name to use (without extension) */
  private String odConnectoidsFileName = DEFAULT_OD_CONNECTOIDS_FILE_NAME;

  /** transfer zones file name to use (without extension) */
  private String transferZonesFileName = DEFAULT_TRANSFER_ZONES_FILE_NAME;

  /** transfer connectoids file name to use (without extension) */
  private String transferConnectoidsFileName = DEFAULT_TRANSFER_CONNECTOIDS_FILE_NAME;

  /** connectoid edges file name to use (without extension) */
  private String connectoidEdgesFileName = DEFAULT_CONNECTOID_EDGES_FILE_NAME;

  /** connectoid segments file name to use (without extension) */
  private String connectoidSegmentsFileName = DEFAULT_CONNECTOID_SEGMENTS_FILE_NAME;

  /** flag indicating whether to persist origin-destination zones */
  private boolean persistOdZones = DEFAULT_PERSIST_OD_ZONES;

  /** flag indicating whether to persist origin-destination connectoids */
  private boolean persistOdConnectoids = DEFAULT_PERSIST_OD_CONNECTOIDS;

  /** flag indicating whether to persist transfer zones */
  private boolean persistTransferZones = DEFAULT_PERSIST_TRANSFER_ZONES;

  /** flag indicating whether to persist transfer connectoids */
  private boolean persistTransferConnectoids = DEFAULT_PERSIST_TRANSFER_CONNECTOIDS;

  /** flag indicating whether to persist the virtual network */
  private boolean persistVirtualNetwork = DEFAULT_PERSIST_VIRTUAL_NETWORK;

  /** default od zones file name to use (without extension) */
  public static final String DEFAULT_OD_ZONES_FILE_NAME = "planit_zones_od";

  /** default od connectoids file name to use (without extension) */
  public static final String DEFAULT_OD_CONNECTOIDS_FILE_NAME = "planit_connectoids_od";

  /** default transfer zones file name to use (without extension) */
  public static final String DEFAULT_TRANSFER_ZONES_FILE_NAME = "planit_zones_transfer";

  /** default transfer connectoids file name to use (without extension) */
  public static final String DEFAULT_TRANSFER_CONNECTOIDS_FILE_NAME = "planit_connectoids_transfer";

  /** default connectoid edges file name to use (without extension) */
  public static final String DEFAULT_CONNECTOID_EDGES_FILE_NAME = "planit_connectoid_edges";

  /** default connectoid segments file name to use (without extension) */
  public static final String DEFAULT_CONNECTOID_SEGMENTS_FILE_NAME = "planit_connectoid_segments";

  /** default persist OD zones flag value */
  public static final boolean DEFAULT_PERSIST_OD_ZONES = true;

  /** default persist OD connectoids flag value */
  public static final boolean DEFAULT_PERSIST_OD_CONNECTOIDS = true;

  /** default persist transfer zones flag value */
  public static final boolean DEFAULT_PERSIST_TRANSFER_ZONES = true;

  /** default persist transfer connectoids flag value */
  public static final boolean DEFAULT_PERSIST_TRANSFER_CONNECTOIDS = true;

  /** default persist virtual network flag value */
  public static final boolean DEFAULT_PERSIST_VIRTUAL_NETWORK = true;

  /**
   * Zoning writer settings made from settings files, such as
   * <pre>
   * planitGeoIoWriterSettings: 1
   * outputDirectory: out
   * zoning:
   *   persistVirtualNetwork: false
   * </pre>
   * <p>
   * The sources apply in order, a later one winning for a replacing key.
   * </p>
   *
   * @param sources in the order they apply
   * @return the settings
   * @throws ProblemsRunTimeException holding every problem found in the sources
   */
  public static GeometryZoningWriterSettings createFromYaml(List<SettingsSource> sources) {
    return new SettingsYamlLoader(GeoIoWriterSettingsSchema.SCHEMA, sources).create(GeometryZoningWriterSettings.class);
  }

  /**
   * Default constructor
   */
  public GeometryZoningWriterSettings() {
    super();
  }

  /**
   * Constructor
   *
   *  @param outputPathDirectory to use
   */
  public GeometryZoningWriterSettings(final String outputPathDirectory) {
    super(outputPathDirectory);
  }

  /**
   * Constructor
   *
   * @param outputPathDirectory to use
   * @param countryName to use
   */
  public GeometryZoningWriterSettings(final String outputPathDirectory, final String countryName) {
    super(outputPathDirectory, countryName);
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public void logSettings(int level) {
    LOGGER.info(LoggingUtils.settingsHeader("Geometry Zoning Writer Settings"));
    super.logSettings(level);
    LOGGER.info(LoggingUtils.settingsValue("Persist OD zones", isPersistOdZones(), level));
    LOGGER.info(LoggingUtils.settingsValue("Persist OD connectoids", isPersistOdConnectoids(), level));
    LOGGER.info(LoggingUtils.settingsValue("Persist transfer zones", isPersistTransferZones(), level));
    LOGGER.info(LoggingUtils.settingsValue("Persist transfer connectoids", isPersistTransferConnectoids(), level));
    LOGGER.info(LoggingUtils.settingsValue("Persist virtual network", isPersistVirtualNetwork(), level));
    LOGGER.info(LoggingUtils.settingsValue("Od zones file name", getOdZonesFileName(), level));
    LOGGER.info(LoggingUtils.settingsValue("Od connectoids file name", getOdConnectoidsFileName(), level));
    LOGGER.info(LoggingUtils.settingsValue("Transfer zones file name", getTransferZonesFileName(), level));
    LOGGER.info(LoggingUtils.settingsValue("Transfer connectoids file name", getTransferConnectoidsFileName(), level));
    LOGGER.info(LoggingUtils.settingsValue("Connectoid edges file name", getConnectoidEdgesFileName(), level));
    LOGGER.info(LoggingUtils.settingsValue("Connectoid segments file name", getConnectoidSegmentsFileName(), level));
  }

  /**
   * Reset content
   */
  public void reset() {
    super.reset();
    this.odZonesFileName = DEFAULT_OD_ZONES_FILE_NAME;
    this.odConnectoidsFileName = DEFAULT_OD_CONNECTOIDS_FILE_NAME;
    this.transferZonesFileName = DEFAULT_TRANSFER_ZONES_FILE_NAME;
    this.transferConnectoidsFileName = DEFAULT_TRANSFER_CONNECTOIDS_FILE_NAME;
    this.connectoidEdgesFileName = DEFAULT_CONNECTOID_EDGES_FILE_NAME;
    this.connectoidSegmentsFileName = DEFAULT_CONNECTOID_SEGMENTS_FILE_NAME;
    this.persistOdZones = DEFAULT_PERSIST_OD_ZONES;
    this.persistOdConnectoids = DEFAULT_PERSIST_OD_CONNECTOIDS;
    this.persistTransferZones = DEFAULT_PERSIST_TRANSFER_ZONES;
    this.persistTransferConnectoids = DEFAULT_PERSIST_TRANSFER_CONNECTOIDS;
    this.persistVirtualNetwork = DEFAULT_PERSIST_VIRTUAL_NETWORK;
  }

  /** flag indicating whether to persist od zones or not
   *
   * @return  true when persisting od zones, false otherwise
   */
  @SettingsRead(key = "persistOdZones")
  public boolean isPersistOdZones() {
    return persistOdZones;
  }

  /**
   * Indicate whether to persist OD zones
   *
   * @param persistOdZones flag to set
   */
  @SettingsWrite(key = "persistOdZones", level = SettingsKeyLevel.STANDARD,
      description = "Write the origin-destination zones")
  public void setPersistOdZones(boolean persistOdZones) {
    this.persistOdZones = persistOdZones;
  }

  /** flag indicating whether to persist transfer zones or not
   *
   * @return  true when persisting transfer zones, false otherwise
   * */
  @SettingsRead(key = "persistTransferZones")
  public boolean isPersistTransferZones() {
    return persistTransferZones;
  }

  /**
   * Indicate whether to persist transfer zones
   *
   * @param persistTransferZones flag to set
   */
  @SettingsWrite(key = "persistTransferZones", level = SettingsKeyLevel.STANDARD,
      description = "Write the transfer zones")
  public void setPersistTransferZones(boolean persistTransferZones) {
    this.persistTransferZones = persistTransferZones;
  }

  /** File name to use (without extension or geometry type suffix)
   *
   * @return file name chosen */
  @SettingsRead(key = "odZonesFileName")
  public String getOdZonesFileName() {
    return odZonesFileName;
  }

  /**
   * The file name to use  (without extension or geometry type suffix)
   *
   * @param fileName file name to use
   */
  @SettingsWrite(key = "odZonesFileName", level = SettingsKeyLevel.UNCOMMON,
      description = "The name of the file of the origin-destination zones, without its extension or geometry type")
  public void setOdZonesFileName(String fileName) {
    this.odZonesFileName = fileName;
  }

  /** transfer zones file name to use  (without extension or geometry type suffix)
   *
   * @return  the transfer zone file name used
   * */
  @SettingsRead(key = "transferZonesFileName")
  public String getTransferZonesFileName() {
    return transferZonesFileName;
  }

  /**
   * The file name to use  (without extension or geometry type suffix)
   *
   * @param fileName file name to use
   */
  @SettingsWrite(key = "transferZonesFileName", level = SettingsKeyLevel.UNCOMMON,
      description = "The name of the file of the transfer zones, without its extension or geometry type")
  public void setTransferZonesFileName(String fileName) {
    this.transferZonesFileName = fileName;
  }

  /** flag indicating whether we should persist the virtual network connecting the zones to a physical network
   * via connectoids edges and edge segments, needs to be true in order for any settings related to the connectoid
   * edges and edges segments to be picked up
   *
   * @return flag
   */
  @SettingsRead(key = "persistVirtualNetwork")
  public boolean isPersistVirtualNetwork() {
    return persistVirtualNetwork;
  }

  /** Set flag indicating whether we should persist the virtual network connecting the zones to a physical network
   * via connectoids edges and edge segments, needs to be true in order for any settings related to the connectoid
   * edges and edges segments to be picked up
   *
   * @param flag to set
   */
  @SettingsWrite(key = "persistVirtualNetwork", level = SettingsKeyLevel.STANDARD,
      description = "Write the virtual network joining the zones to the physical network: the connectoid edges and "
          + "connectoid segments")
  public void setPersistVirtualNetwork(boolean flag) {
    this.persistVirtualNetwork = flag;
  }

  /**
   * Verify if origin-destination connectoids are persisted
   *
   * @return true when persisted, false otherwise
   */
  @SettingsRead(key = "persistOdConnectoids")
  public boolean isPersistOdConnectoids() {
    return persistOdConnectoids;
  }

  /**
   * Set whether origin-destination connectoids are persisted
   *
   * @param persistOdConnectoids true to persist, false otherwise
   */
  @SettingsWrite(key = "persistOdConnectoids", level = SettingsKeyLevel.STANDARD,
      description = "Write the connectoids of the origin-destination zones")
  public void setPersistOdConnectoids(boolean persistOdConnectoids) {
    this.persistOdConnectoids = persistOdConnectoids;
  }

  /**
   * Verify if transfer connectoids are persisted
   *
   * @return true when persisted, false otherwise
   */
  @SettingsRead(key = "persistTransferConnectoids")
  public boolean isPersistTransferConnectoids() {
    return persistTransferConnectoids;
  }

  /**
   * Set whether transfer connectoids are persisted
   *
   * @param persistTransferConnectoids true to persist, false otherwise
   */
  @SettingsWrite(key = "persistTransferConnectoids", level = SettingsKeyLevel.STANDARD,
      description = "Write the connectoids of the transfer zones")
  public void setPersistTransferConnectoids(boolean persistTransferConnectoids) {
    this.persistTransferConnectoids = persistTransferConnectoids;
  }

  /** File name to use (without extension or geometry type suffix)
   *
   * @return file name chosen */
  @SettingsRead(key = "odConnectoidsFileName")
  public String getOdConnectoidsFileName() {
    return odConnectoidsFileName;
  }

  /**
   * The file name to use  (without extension or geometry type suffix)
   *
   * @param fileName file name to use
   */
  @SettingsWrite(key = "odConnectoidsFileName", level = SettingsKeyLevel.UNCOMMON,
      description = "The name of the file of the origin-destination connectoids, without its extension or geometry "
          + "type")
  public void setOdConnectoidsFileName(String fileName) {
    this.odConnectoidsFileName = fileName;
  }

  /** File name to use (without extension or geometry type suffix)
   *
   * @return file name chosen */
  @SettingsRead(key = "transferConnectoidsFileName")
  public String getTransferConnectoidsFileName() {
    return transferConnectoidsFileName;
  }

  /**
   * The file name to use  (without extension or geometry type suffix)
   *
   * @param fileName file name to use
   */
  @SettingsWrite(key = "transferConnectoidsFileName", level = SettingsKeyLevel.UNCOMMON,
      description = "The name of the file of the transfer connectoids, without its extension or geometry type")
  public void setTransferConnectoidsFileName(String fileName) {
    this.transferConnectoidsFileName = fileName;
  }

  /** File name to use (without extension or geometry type suffix)
   *
   * @return file name chosen */
  @SettingsRead(key = "connectoidEdgesFileName")
  public String getConnectoidEdgesFileName() {
    return connectoidEdgesFileName;
  }

  /**
   * The file name to use  (without extension or geometry type suffix)
   *
   * @param fileName file name to use
   */
  @SettingsWrite(key = "connectoidEdgesFileName", level = SettingsKeyLevel.UNCOMMON,
      description = "The name of the file of the connectoid edges, without its extension or geometry type")
  public void setConnectoidEdgesFileName(String fileName) {
    this.connectoidEdgesFileName = fileName;
  }

  /** File name to use (without extension or geometry type suffix)
   *
   * @return file name chosen */
  @SettingsRead(key = "connectoidSegmentsFileName")
  public String getConnectoidSegmentsFileName() {
    return connectoidSegmentsFileName;
  }

  /**
   * The file name to use  (without extension or geometry type suffix)
   *
   * @param fileName file name to use
   */
  @SettingsWrite(key = "connectoidSegmentsFileName", level = SettingsKeyLevel.UNCOMMON,
      description = "The name of the file of the connectoid segments, without its extension or geometry type")
  public void setConnectoidSegmentsFileName(String fileName) {
    this.connectoidSegmentsFileName = fileName;
  }
}
