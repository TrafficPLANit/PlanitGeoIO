package org.goplanit.geoio.converter.zoning;

import java.util.logging.Logger;

import org.geotools.api.referencing.crs.CoordinateReferenceSystem;
import org.goplanit.geoio.util.GeoIoReaderSettings;
import org.goplanit.utils.id.IdMapperType;
import org.goplanit.utils.misc.LoggingUtils;
import org.goplanit.utils.settings.annotations.SettingsKeyLevel;
import org.goplanit.utils.settings.annotations.SettingsRead;
import org.goplanit.utils.settings.annotations.SettingsWrite;

/**
 * The GeoIO zoning reader settings a settings file can set: where the zones are read from, in which coordinate
 * reference system, from which layer and field, and which id of each zone that field gives
 * <p>
 * The reader's filter of which zones to read is a GeoTools filter made in code, which a settings file cannot hold, so
 * it sits on {@link GeometryZoningReaderSettings}, which extends this class, and every key of the reader's own sits
 * here, in the {@code zoning} section of its settings file; the file read sits at the top level, as for every GeoIO
 * reader ({@link GeoIoReaderSettings}), for example
 * </p>
 * <pre>
 * planitGeoIoReaderSettings: 1
 * inputSource: sa2.shp
 * zoning:
 *   sourceCrs: EPSG:4283
 *   zoneLayerName: sa2
 *   zoneIdField: SA2_CODE
 * </pre>
 *
 * @author markr
 */
public abstract class GeometryZoningReaderYamlKeyedSettings extends GeoIoReaderSettings {

  /** logger to use */
  private static final Logger LOGGER =
      Logger.getLogger(GeometryZoningReaderYamlKeyedSettings.class.getCanonicalName());

  /** the coordinate reference system of the zones read, null when not given */
  private CoordinateReferenceSystem sourceCrs = null;

  /** the name of the layer holding the zones, null when not given */
  private String zoneLayerName = null;

  /** the name of the field holding the id of each zone, null when not given */
  private String zoneIdField = null;

  /** which id of each zone the zone id field gives */
  private IdMapperType idMapperType = DEFAULT_ID_MAPPER_TYPE;

  /** Constructor, without an input source */
  protected GeometryZoningReaderYamlKeyedSettings() {
    super();
  }

  /**
   * the default id each zone's id field gives: its external id, so the ids PLANit gives the zones are contiguous and
   * number based
   */
  public static final IdMapperType DEFAULT_ID_MAPPER_TYPE = IdMapperType.EXTERNAL_ID;

  /**
   * The coordinate reference system of the zones read, to project from when it differs from the destination one
   *
   * @return the coordinate reference system, null when not given
   */
  @SettingsRead(key = "sourceCrs")
  public CoordinateReferenceSystem getSourceCrs() {
    return sourceCrs;
  }

  /**
   * Set the coordinate reference system of the zones read
   *
   * @param sourceCrs to use
   */
  @SettingsWrite(key = "sourceCrs", level = SettingsKeyLevel.STANDARD,
      description = "The coordinate reference system of the zones read, by its code, such as EPSG:4283")
  public void setSourceCrs(CoordinateReferenceSystem sourceCrs) {
    this.sourceCrs = sourceCrs;
  }

  /**
   * The name of the layer holding the zones
   *
   * @return the layer name, null when not given
   */
  @SettingsRead(key = "zoneLayerName")
  public String getZoneLayerName() {
    return zoneLayerName;
  }

  /**
   * Set the name of the layer holding the zones
   *
   * @param zoneLayerName to use
   */
  @SettingsWrite(key = "zoneLayerName", level = SettingsKeyLevel.STANDARD,
      description = "The layer holding the zones: a GeoPackage table, or a shape file's name without its extension")
  public void setZoneLayerName(String zoneLayerName) {
    this.zoneLayerName = zoneLayerName;
  }

  /**
   * The name of the field holding the id of each zone
   *
   * @return the field name, null when not given
   */
  @SettingsRead(key = "zoneIdField")
  public String getZoneIdField() {
    return zoneIdField;
  }

  /**
   * Set the name of the field holding the id of each zone
   *
   * @param zoneIdField to use
   */
  @SettingsWrite(key = "zoneIdField", level = SettingsKeyLevel.STANDARD,
      description = "The field of the zone layer holding the id of each zone")
  public void setZoneIdField(String zoneIdField) {
    this.zoneIdField = zoneIdField;
  }

  /**
   * Which id of each zone the zone id field gives: its XML id or its external id
   *
   * @return the id given
   */
  @SettingsRead(key = "idMapperType")
  public IdMapperType getIdMapperType() {
    return idMapperType;
  }

  /**
   * Set which id of each zone the zone id field gives: its XML id or its external id
   *
   * @param idMapperType to use
   */
  @SettingsWrite(key = "idMapperType", level = SettingsKeyLevel.UNCOMMON,
      description = "Which id of each zone the zone id field gives; ID is not allowed")
  public void setIdMapperType(IdMapperType idMapperType) {
    this.idMapperType = idMapperType;
  }

  /**
   * Put every key back to its default, the input source included
   */
  @Override
  public void reset() {
    super.reset();
    this.sourceCrs = null;
    this.zoneLayerName = null;
    this.zoneIdField = null;
    this.idMapperType = DEFAULT_ID_MAPPER_TYPE;
  }

  /**
   * Log every key, the input source included
   *
   * @param level indentation level to apply
   */
  @Override
  public void logSettings(int level) {
    super.logSettings(level);
    LOGGER.info(LoggingUtils.settingsValue(
        "Input source CRS", getSourceCrs() == null ? "not set" : getSourceCrs().getName(), level));
    LOGGER.info(LoggingUtils.settingsValue("Layer name", getZoneLayerName(), level));
    LOGGER.info(LoggingUtils.settingsValue("Layer zone id field name", getZoneIdField(), level));
    LOGGER.info(LoggingUtils.settingsValue("Id mapping", getIdMapperType(), level));
  }
}
