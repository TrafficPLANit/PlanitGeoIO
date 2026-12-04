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
@SettingsSection(key = "routedServices", level = SettingsKeyLevel.STANDARD,
    description = "The settings of writing the routed services")
public class GeometryRoutedServicesWriterSettings extends GeoIoLayeredWriterSettings
    implements ConverterWriterSettings {

  /** logger to use */
  private static final Logger LOGGER = Logger.getLogger(GeometryRoutedServicesWriterSettings.class.getCanonicalName());

  /** services file name to use (without extension) */
  private String servicesFileName = DEFAULT_SERVICES_FILE_NAME;

  /** trip schedules file name to use (without extension) */
  private String tripSchedulesFileName = DEFAULT_TRIP_SCHEDULES_FILE_NAME;

  /** trip frequencies file name to use (without extension) */
  private String tripFrequencyFileName = DEFAULT_TRIP_FREQUENCIES_FILE_NAME;

  /** flag indicating whether to persist services */
  private boolean persistServices = DEFAULT_PERSIST_SERVICES;

  /** flag indicating whether to persist schedule-based trips */
  private boolean persistTripsSchedule = DEFAULT_PERSIST_TRIPS_SCHEDULE;

  /** flag indicating whether to persist frequency-based trips */
  private boolean persistTripsFrequency = DEFAULT_PERSIST_TRIPS_FREQUENCY;

  /** default services file name to use (without extension) */
  public static final String DEFAULT_SERVICES_FILE_NAME = "planit_service";

  /** default trip schedules file name to use (without extension) */
  public static final String DEFAULT_TRIP_SCHEDULES_FILE_NAME = "planit_trip_schedule";

  /** default trip frequencies file name to use (without extension) */
  public static final String DEFAULT_TRIP_FREQUENCIES_FILE_NAME = "planit_trip_frequency";

  /** default persist services flag value */
  public static final boolean DEFAULT_PERSIST_SERVICES = true;

  /** default persist trips (schedule based) flag value */
  public static final boolean DEFAULT_PERSIST_TRIPS_SCHEDULE = true;

  /** default persist trips (frequency based) flag value */
  public static final boolean DEFAULT_PERSIST_TRIPS_FREQUENCY = true;

  /**
   * Routed services writer settings made from settings files, such as
   * <pre>
   * planitGeoIoWriterSettings: 1
   * outputDirectory: out
   * routedServices:
   *   persistTripsSchedule: false
   * </pre>
   * <p>
   * The sources apply in order, a later one winning for a replacing key.
   * </p>
   *
   * @param sources in the order they apply
   * @return the settings
   * @throws ProblemsRunTimeException holding every problem found in the sources
   */
  public static GeometryRoutedServicesWriterSettings createFromYaml(List<SettingsSource> sources) {
    return new SettingsYamlLoader(GeoIoWriterSettingsSchema.SCHEMA, sources)
        .create(GeometryRoutedServicesWriterSettings.class);
  }

  /**
   * Default constructor
   */
  public GeometryRoutedServicesWriterSettings() {
    super();
  }

  /**
   * Constructor
   *
   *  @param outputPathDirectory to use
   */
  public GeometryRoutedServicesWriterSettings(final String outputPathDirectory) {
    super(outputPathDirectory);
  }

  /**
   * Constructor
   *
   * @param outputPathDirectory to use
   * @param countryName to use
   */
  public GeometryRoutedServicesWriterSettings(final String outputPathDirectory, final String countryName) {
    super(outputPathDirectory, countryName);
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public void logSettings(int level) {
    LOGGER.info(LoggingUtils.settingsHeader("Geometry Routed Services Writer Settings"));
    super.logSettings(level);
    LOGGER.info(LoggingUtils.settingsValue("Persist services", isPersistServices(), level));
    LOGGER.info(LoggingUtils.settingsValue("Persist trips schedule", isPersistTripsSchedule(), level));
    LOGGER.info(LoggingUtils.settingsValue("Persist trips frequency", isPersistTripsFrequency(), level));
    LOGGER.info(LoggingUtils.settingsValue("Services file name", getServicesFileName(), level));
    LOGGER.info(LoggingUtils.settingsValue("Trips schedule file name", getTripsScheduleFileName(), level));
    LOGGER.info(LoggingUtils.settingsValue("Trips frequency file name", getTripsFrequencyFileName(), level));
  }

  /**
   * Reset content
   */
  public void reset() {
    super.reset();
    this.servicesFileName = DEFAULT_SERVICES_FILE_NAME;
    this.tripSchedulesFileName = DEFAULT_TRIP_SCHEDULES_FILE_NAME;
    this.tripFrequencyFileName = DEFAULT_TRIP_FREQUENCIES_FILE_NAME;
    this.persistServices = DEFAULT_PERSIST_SERVICES;
    this.persistTripsSchedule = DEFAULT_PERSIST_TRIPS_SCHEDULE;
    this.persistTripsFrequency = DEFAULT_PERSIST_TRIPS_FREQUENCY;
  }

  /**
   * The services file name to use (without extension)
   *
   * @return services file name
   */
  @SettingsRead(key = "servicesFileName")
  public String getServicesFileName() {
    return servicesFileName;
  }

  /**
   * Set the services file name to use (without extension)
   *
   * @param servicesFileName to use
   */
  @SettingsWrite(key = "servicesFileName", level = SettingsKeyLevel.UNCOMMON,
      description = "The name of the file of the routed services, without its extension")
  public void setServicesFileName(String servicesFileName) {
    this.servicesFileName = servicesFileName;
  }

  /**
   * The schedule-based trips file name to use (without extension)
   *
   * @return schedule-based trips file name
   */
  @SettingsRead(key = "tripsScheduleFileName")
  public String getTripsScheduleFileName() {
    return tripSchedulesFileName;
  }

  /**
   * Set the schedule-based trips file name to use (without extension)
   *
   * @param tripSchedulesFileName to use
   */
  @SettingsWrite(key = "tripsScheduleFileName", level = SettingsKeyLevel.UNCOMMON,
      description = "The name of the file of the schedule based trips, without its extension")
  public void setTripsScheduleFileName(String tripSchedulesFileName) {
    this.tripSchedulesFileName = tripSchedulesFileName;
  }

  /**
   * The frequency-based trips file name to use (without extension)
   *
   * @return frequency-based trips file name
   */
  @SettingsRead(key = "tripsFrequencyFileName")
  public String getTripsFrequencyFileName() {
    return tripFrequencyFileName;
  }

  /**
   * Set the frequency-based trips file name to use (without extension)
   *
   * @param tripFrequencyFileName to use
   */
  @SettingsWrite(key = "tripsFrequencyFileName", level = SettingsKeyLevel.UNCOMMON,
      description = "The name of the file of the frequency based trips, without its extension")
  public void setTripsFrequencyFileName(String tripFrequencyFileName) {
    this.tripFrequencyFileName = tripFrequencyFileName;
  }

  /**
   * Verify if services are persisted
   *
   * @return true when persisted, false otherwise
   */
  @SettingsRead(key = "persistServices")
  public boolean isPersistServices() {
    return persistServices;
  }

  /**
   * Set whether services are persisted
   *
   * @param persistServices true to persist, false otherwise
   */
  @SettingsWrite(key = "persistServices", level = SettingsKeyLevel.STANDARD,
      description = "Write the routed services")
  public void setPersistServices(boolean persistServices) {
    this.persistServices = persistServices;
  }

  /**
   * Verify if schedule-based trips are persisted
   *
   * @return true when persisted, false otherwise
   */
  @SettingsRead(key = "persistTripsSchedule")
  public boolean isPersistTripsSchedule() {
    return persistTripsSchedule;
  }

  /**
   * Set whether schedule-based trips are persisted
   *
   * @param persistTripsSchedule true to persist, false otherwise
   */
  @SettingsWrite(key = "persistTripsSchedule", level = SettingsKeyLevel.STANDARD,
      description = "Write the schedule based trips")
  public void setPersistTripsSchedule(boolean persistTripsSchedule) {
    this.persistTripsSchedule = persistTripsSchedule;
  }

  /**
   * Verify if frequency-based trips are persisted
   *
   * @return true when persisted, false otherwise
   */
  @SettingsRead(key = "persistTripsFrequency")
  public boolean isPersistTripsFrequency() {
    return persistTripsFrequency;
  }

  /**
   * Set whether frequency-based trips are persisted
   *
   * @param persistTripsFrequency true to persist, false otherwise
   */
  @SettingsWrite(key = "persistTripsFrequency", level = SettingsKeyLevel.STANDARD,
      description = "Write the frequency based trips")
  public void setPersistTripsFrequency(boolean persistTripsFrequency) {
    this.persistTripsFrequency = persistTripsFrequency;
  }

}
