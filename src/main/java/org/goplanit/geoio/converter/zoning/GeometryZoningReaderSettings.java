package org.goplanit.geoio.converter.zoning;

import org.geotools.api.filter.Filter;
import org.geotools.api.filter.FilterFactory;
import org.geotools.api.referencing.crs.CoordinateReferenceSystem;
import org.geotools.factory.CommonFactoryFinder;
import org.goplanit.geoio.util.GeoIoReaderSettingsSchema;
import org.goplanit.utils.exceptions.ProblemsRunTimeException;
import org.goplanit.utils.misc.LoggingUtils;
import org.goplanit.utils.settings.SettingsSource;
import org.goplanit.utils.settings.SettingsYamlLoader;
import org.goplanit.utils.settings.annotations.NoSettingsKey;
import org.goplanit.utils.settings.annotations.SettingsKeyLevel;
import org.goplanit.utils.settings.annotations.SettingsSection;

import java.util.List;
import java.util.logging.Logger;

/**
 * Settings of the GeoIO zoning reader, which reads zones and their geometries from a shape file or GeoPackage
 * <p>
 * Every key sits on {@link GeometryZoningReaderYamlKeyedSettings}, so a settings file can set it; these settings add
 * the filter of which zones to read, a GeoTools filter made in code, such as the zones whose code is below a limit,
 * which a settings file cannot hold.
 * </p>
 */
@SettingsSection(key = "zoning", level = SettingsKeyLevel.STANDARD, description = "The settings of reading the zoning")
public class GeometryZoningReaderSettings extends GeometryZoningReaderYamlKeyedSettings {

  /** logger to use */
  private static final Logger LOGGER = Logger.getLogger(GeometryZoningReaderSettings.class.getCanonicalName());

  /** the filter of which zones to read, null to read every zone */
  private Filter gisFilter = null;

  /**
   * Zoning reader settings made from settings files, such as
   * <pre>
   * planitGeoIoReaderSettings: 1
   * inputSource: sa2.shp
   * zoning:
   *   zoneIdField: SA2_CODE
   * </pre>
   * <p>
   * The sources apply in order, a later one winning for a replacing key.
   * </p>
   *
   * @param sources in the order they apply
   * @return the settings
   * @throws ProblemsRunTimeException holding every problem found in the sources
   */
  public static GeometryZoningReaderSettings createFromYaml(List<SettingsSource> sources) {
    return new SettingsYamlLoader(GeoIoReaderSettingsSchema.SCHEMA, sources).create(GeometryZoningReaderSettings.class);
  }

  /**
   * Access to filter factory to construct filters on spatial zone parsing
   *
   * @return filter factory
   */
  public static FilterFactory getFilterFactory(){
    return CommonFactoryFinder.getFilterFactory();
  }

  /** Default constructor
   *
   */
  public GeometryZoningReaderSettings(){
    super();
  }

  /**
   * Constructor
   *
   * @param inputSource to use
   * @param sourceCrs related to the zoning Uri content
   */
  public GeometryZoningReaderSettings(final String inputSource, final CoordinateReferenceSystem sourceCrs){
    super();
    setInputSource(inputSource);
    setSourceCrs(sourceCrs);
  }

  /**
   * Set a filter on the parsing of zones gis layer
   *
   * @param gisFilter to apply
   */
  @NoSettingsKey(reason = "a GeoTools filter, made in code, which a settings file cannot hold")
  public void setGisFilter(Filter gisFilter) {
    this.gisFilter = gisFilter;
  }

  /**
   * get filter
   *
   * @return gisFilter
   */
  public Filter getGisFilter() {
    return this.gisFilter;
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public void reset() {
    super.reset();
    this.gisFilter = null;
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public void logSettings(int level) {
    LOGGER.info(LoggingUtils.settingsHeader("Geometry Zoning Reader Settings"));
    super.logSettings(level);
    LOGGER.info(LoggingUtils.settingsValue("GIS zone filter", getGisFilter(), level));
  }

}
