package org.goplanit.geoio.util;

import org.goplanit.utils.misc.LoggingUtils;
import org.goplanit.utils.settings.annotations.SettingsKeyLevel;
import org.goplanit.utils.settings.annotations.SettingsRead;
import org.goplanit.utils.settings.annotations.SettingsWrite;

import java.util.logging.Logger;

/**
 * Settings of a GeoIO writer writing the files of each layer apart, the names of a layer's files starting with the
 * layer prefix
 * <p>
 * For example, network writer settings whose files are named such as {@code road_1_planit_links}:
 * </p>
 * <pre>
 * planitGeoIoWriterSettings: 1
 * outputDirectory: out
 * network:
 *   layerPrefix: road
 * </pre>
 * <p>
 * The network, service network and routed services writers each write their layers apart, so they share the layer
 * prefix through this class. It lies below the class giving the header ({@link GeoIoWriterSettings}), so its key sits
 * in the section of each writer's type, not at the top level.
 * </p>
 *
 * @author markr
 */
public abstract class GeoIoLayeredWriterSettings extends GeoIoWriterSettings {

  /** logger to use */
  private static final Logger LOGGER = Logger.getLogger(GeoIoLayeredWriterSettings.class.getCanonicalName());

  /** the start of the names of each layer's files, followed by the layer's id and the file name */
  private String layerPrefix = DEFAULT_LAYER_PREFIX;

  /**
   * Default constructor
   */
  protected GeoIoLayeredWriterSettings() {
    super();
  }

  /**
   * Constructor
   *
   * @param outputPathDirectory to use
   */
  protected GeoIoLayeredWriterSettings(final String outputPathDirectory) {
    super(outputPathDirectory);
  }

  /**
   * Constructor
   *
   * @param outputPathDirectory to use
   * @param countryName to use
   */
  protected GeoIoLayeredWriterSettings(final String outputPathDirectory, final String countryName) {
    super(outputPathDirectory, countryName);
  }

  /** default prefix each layer prepends to its file names */
  public static final String DEFAULT_LAYER_PREFIX = "layer";

  /**
   * {@inheritDoc}
   */
  @Override
  public void logSettings(int level) {
    super.logSettings(level);
    LOGGER.info(LoggingUtils.settingsValue("Layer prefix", getLayerPrefix(), level));
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public void reset() {
    super.reset();
    this.layerPrefix = DEFAULT_LAYER_PREFIX;
  }

  /**
   * The prefix each layer prepends to its file names, as in prefix_layer id_file name
   *
   * @return layer prefix
   */
  @SettingsRead(key = "layerPrefix")
  public String getLayerPrefix() {
    return layerPrefix;
  }

  /**
   * Set the prefix each layer prepends to its file names
   *
   * @param layerPrefix to use
   */
  @SettingsWrite(key = "layerPrefix", level = SettingsKeyLevel.RARE,
      description = "The start of the names of each layer's files, followed by the layer's id and the file name, such "
          + "as layer_1_planit_links")
  public void setLayerPrefix(String layerPrefix) {
    this.layerPrefix = layerPrefix;
  }
}
