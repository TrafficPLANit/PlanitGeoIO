package org.goplanit.geoio.converter.network;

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
@SettingsSection(key = "network", level = SettingsKeyLevel.STANDARD,
    description = "The settings of writing the network")
public class GeometryNetworkWriterSettings extends GeoIoLayeredWriterSettings implements ConverterWriterSettings {

  /** logger to use */
  private static final Logger LOGGER = Logger.getLogger(GeometryNetworkWriterSettings.class.getCanonicalName());

  /** flag indicating if conjugate network is to be persisted */
  private boolean persistConjugate = DEFAULT_PERSIST_CONJUGATE_NETWORK;

  /** links file name to use */
  private String linksFileName = DEFAULT_LINKS_FILE_NAME;

  /** link segments file name to use */
  private String linkSegmentsFileName = DEFAULT_LINKSEGMENTS_FILE_NAME;

  /** nodes file name to use */
  private String nodesFileName = DEFAULT_NODES_FILE_NAME;

  /** flag indicating whether to persist links or not */
  private boolean persistLinks = DEFAULT_PERSIST_LINKS;

  /** flag indicating whether to persist link segments or not */
  private boolean persistLinkSegments = DEFAULT_PERSIST_LINKSEGMENTS;

  /** flag indicating whether to persist nodes or not */
  private boolean persistNodes =  DEFAULT_PERSIST_NODES;

  /** flag indicating whether to persist the intersection nodes or not: one row per intersection, with its properties
   * and its member nodes as a multi point */
  private boolean persistIntersectionNodes = DEFAULT_PERSIST_INTERSECTION_NODES;

  /** flag indicating whether to persist the approach and internal segments of intersections or not */
  private boolean persistIntersectionSegments = DEFAULT_PERSIST_INTERSECTION_SEGMENTS;

  /** flag indicating whether to persist the movements of spatial intersections or not */
  private boolean persistIntersectionMovements = DEFAULT_PERSIST_INTERSECTION_MOVEMENTS;

  /** flag indicating whether the geometry of a movement runs through the internal segments it passes, or holds only its
   * from and to segment */
  private boolean intersectionMovementGeometryThroughInternalSegments =
      DEFAULT_INTERSECTION_MOVEMENT_GEOMETRY_THROUGH_INTERNAL_SEGMENTS;

  /** intersection nodes file name to use */
  private String intersectionNodesFileName = DEFAULT_INTERSECTION_NODES_FILE_NAME;

  /** intersection segments file name to use */
  private String intersectionSegmentsFileName = DEFAULT_INTERSECTION_SEGMENTS_FILE_NAME;

  /** intersection movements file name to use */
  private String intersectionMovementsFileName = DEFAULT_INTERSECTION_MOVEMENTS_FILE_NAME;

  /** default links file name to use (without extension)*/
  public static final String DEFAULT_LINKS_FILE_NAME = "planit_links";

  /** default link segments file name to use (without extension)*/
  public static final String DEFAULT_LINKSEGMENTS_FILE_NAME = "planit_linksegments";

  /** default nodes file name to use (without extension) */
  public static final String DEFAULT_NODES_FILE_NAME = "planit_nodes";

  /** default intersection nodes file name to use (without extension) */
  public static final String DEFAULT_INTERSECTION_NODES_FILE_NAME = "planit_intersection_nodes";

  /** default intersection segments file name to use (without extension) */
  public static final String DEFAULT_INTERSECTION_SEGMENTS_FILE_NAME = "planit_intersection_segments";

  /** default intersection movements file name to use (without extension) */
  public static final String DEFAULT_INTERSECTION_MOVEMENTS_FILE_NAME = "planit_intersection_movements";

  /** default prefix of the conjugate network's file names */
  public static final String DEFAULT_CONJUGATE_PREFIX = "conjugate_";

  /** default persist links flag value */
  public static final boolean DEFAULT_PERSIST_LINKS = true;

  /** default persist link segments flag value */
  public static final boolean DEFAULT_PERSIST_LINKSEGMENTS = true;

  /** default persist conjugate network flag value */
  public static final boolean DEFAULT_PERSIST_CONJUGATE_NETWORK = false;


  /** default persist nodes flag value */
  public static final boolean DEFAULT_PERSIST_NODES = true;

  /** default persist intersection nodes flag value */
  public static final boolean DEFAULT_PERSIST_INTERSECTION_NODES = true;

  /** default persist intersection segments flag value */
  public static final boolean DEFAULT_PERSIST_INTERSECTION_SEGMENTS = true;

  /** default persist intersection movements flag value */
  public static final boolean DEFAULT_PERSIST_INTERSECTION_MOVEMENTS = true;

  /** default flag value for the geometry of a movement running through the internal segments it passes */
  public static final boolean DEFAULT_INTERSECTION_MOVEMENT_GEOMETRY_THROUGH_INTERNAL_SEGMENTS = true;

  /**
   * Network writer settings made from settings files, such as
   * <pre>
   * planitGeoIoWriterSettings: 1
   * outputDirectory: out
   * network:
   *   persistNodes: false
   * </pre>
   * <p>
   * The sources apply in order, a later one winning for a replacing key.
   * </p>
   *
   * @param sources in the order they apply
   * @return the settings
   * @throws ProblemsRunTimeException holding every problem found in the sources
   */
  public static GeometryNetworkWriterSettings createFromYaml(List<SettingsSource> sources) {
    return new SettingsYamlLoader(GeoIoWriterSettingsSchema.SCHEMA, sources)
        .create(GeometryNetworkWriterSettings.class);
  }

  /**
   * Default constructor
   */
  public GeometryNetworkWriterSettings() {
    super();
  }

  /**
   * Constructor
   *
   *  @param outputPathDirectory to use
   */
  public GeometryNetworkWriterSettings(final String outputPathDirectory) {
    super(outputPathDirectory);
  }

  /**
   * Constructor
   *
   * @param outputPathDirectory to use
   * @param countryName to use
   */
  public GeometryNetworkWriterSettings(final String outputPathDirectory, final String countryName) {
    super(outputPathDirectory, countryName);
  }

  /**
   * The links file name to use (without extension)
   *
   * @return links file name
   */
  @SettingsRead(key = "linksFileName")
  public String getLinksFileName() {
    return linksFileName;
  }

  /**
   * Set the links file name to use (without extension)
   *
   * @param linksFileName to use
   */
  @SettingsWrite(key = "linksFileName", level = SettingsKeyLevel.UNCOMMON,
      description = "The name of the file of the links, without its extension")
  public void setLinksFileName(String linksFileName) {
    this.linksFileName = linksFileName;
  }

  /**
   * The link segments file name to use (without extension)
   *
   * @return link segments file name
   */
  @SettingsRead(key = "linkSegmentsFileName")
  public String getLinkSegmentsFileName() {
    return linkSegmentsFileName;
  }

  /**
   * Set the link segments file name to use (without extension)
   *
   * @param linkSegmentsFileName to use
   */
  @SettingsWrite(key = "linkSegmentsFileName", level = SettingsKeyLevel.UNCOMMON,
      description = "The name of the file of the link segments, without its extension")
  public void setLinkSegmentsFileName(String linkSegmentsFileName) {
    this.linkSegmentsFileName = linkSegmentsFileName;
  }

  /**
   * The nodes file name to use (without extension)
   *
   * @return nodes file name
   */
  @SettingsRead(key = "nodesFileName")
  public String getNodesFileName() {
    return nodesFileName;
  }

  /**
   * Set the nodes file name to use (without extension)
   *
   * @param nodesFileName to use
   */
  @SettingsWrite(key = "nodesFileName", level = SettingsKeyLevel.UNCOMMON,
      description = "The name of the file of the nodes, without its extension")
  public void setNodesFileName(String nodesFileName) {
    this.nodesFileName = nodesFileName;
  }

  /**
   * Verify if links are persisted
   *
   * @return true when persisted, false otherwise
   */
  @SettingsRead(key = "persistLinks")
  public boolean isPersistLinks() {
    return persistLinks;
  }

  /**
   * Verify if link segments are persisted
   *
   * @return true when persisted, false otherwise
   */
  @SettingsRead(key = "persistLinkSegments")
  public boolean isPersistLinkSegments() {
    return persistLinkSegments;
  }

  /**
   * Set whether links are persisted
   *
   * @param persistLinks true to persist, false otherwise
   */
  @SettingsWrite(key = "persistLinks", level = SettingsKeyLevel.STANDARD,
      description = "Write the links")
  public void setPersistLinks(boolean persistLinks) {
    this.persistLinks = persistLinks;
  }

  /**
   * Set whether link segments are persisted
   *
   * @param persistLinkSegments true to persist, false otherwise
   */
  @SettingsWrite(key = "persistLinkSegments", level = SettingsKeyLevel.STANDARD,
      description = "Write the link segments")
  public void setPersistLinkSegments(boolean persistLinkSegments) {
    this.persistLinkSegments = persistLinkSegments;
  }

  /**
   * Verify if nodes are persisted
   *
   * @return true when persisted, false otherwise
   */
  @SettingsRead(key = "persistNodes")
  public boolean isPersistNodes() {
    return persistNodes;
  }

  /**
   * Set whether nodes are persisted
   *
   * @param persistNodes true to persist, false otherwise
   */
  @SettingsWrite(key = "persistNodes", level = SettingsKeyLevel.STANDARD,
      description = "Write the nodes")
  public void setPersistNodes(boolean persistNodes) {
    this.persistNodes = persistNodes;
  }

  /**
   * Verify if the intersection nodes are persisted: one row per intersection, with its properties and its member
   * nodes as a multi point
   *
   * @return true when persisted, false otherwise
   */
  @SettingsRead(key = "persistIntersectionNodes")
  public boolean isPersistIntersectionNodes() {
    return persistIntersectionNodes;
  }

  /**
   * Set whether the intersection nodes are persisted, see {@link #isPersistIntersectionNodes()}
   *
   * @param persistIntersectionNodes true to persist, false otherwise
   */
  @SettingsWrite(key = "persistIntersectionNodes", level = SettingsKeyLevel.STANDARD,
      description = "Write the intersection nodes")
  public void setPersistIntersectionNodes(boolean persistIntersectionNodes) {
    this.persistIntersectionNodes = persistIntersectionNodes;
  }

  /**
   * Verify if the approach and internal segments of intersections are persisted
   *
   * @return true when persisted, false otherwise
   */
  @SettingsRead(key = "persistIntersectionSegments")
  public boolean isPersistIntersectionSegments() {
    return persistIntersectionSegments;
  }

  /**
   * Set whether the approach and internal segments of intersections are persisted
   *
   * @param persistIntersectionSegments true to persist, false otherwise
   */
  @SettingsWrite(key = "persistIntersectionSegments", level = SettingsKeyLevel.STANDARD,
      description = "Write the approach and internal link segments of the intersections")
  public void setPersistIntersectionSegments(boolean persistIntersectionSegments) {
    this.persistIntersectionSegments = persistIntersectionSegments;
  }

  /**
   * Verify if the movements of spatial intersections are persisted
   *
   * @return true when persisted, false otherwise
   */
  @SettingsRead(key = "persistIntersectionMovements")
  public boolean isPersistIntersectionMovements() {
    return persistIntersectionMovements;
  }

  /**
   * Set whether the movements of spatial intersections are persisted
   *
   * @param persistIntersectionMovements true to persist, false otherwise
   */
  @SettingsWrite(key = "persistIntersectionMovements", level = SettingsKeyLevel.STANDARD,
      description = "Write the movements through the spatial intersections")
  public void setPersistIntersectionMovements(boolean persistIntersectionMovements) {
    this.persistIntersectionMovements = persistIntersectionMovements;
  }

  /**
   * Verify if the geometry of a persisted movement runs through the internal segments it passes: its from segment, the
   * internal segments on its shortest connection, and its to segment. Otherwise it holds only its from and to segment
   *
   * @return true when it runs through the internal segments, false otherwise
   */
  @SettingsRead(key = "intersectionMovementGeometryThroughInternalSegments")
  public boolean isIntersectionMovementGeometryThroughInternalSegments() {
    return intersectionMovementGeometryThroughInternalSegments;
  }

  /**
   * Set whether the geometry of a persisted movement runs through the internal segments it passes, see
   * {@link #isIntersectionMovementGeometryThroughInternalSegments()}
   *
   * @param intersectionMovementGeometryThroughInternalSegments true to run through them, false for only the from and to
   *                                                            segment
   */
  @SettingsWrite(key = "intersectionMovementGeometryThroughInternalSegments", level = SettingsKeyLevel.UNCOMMON,
      description = "Give each movement written the line through the internal link segments it passes")
  public void setIntersectionMovementGeometryThroughInternalSegments(
      boolean intersectionMovementGeometryThroughInternalSegments) {
    this.intersectionMovementGeometryThroughInternalSegments = intersectionMovementGeometryThroughInternalSegments;
  }

  /**
   * The intersection nodes file name to use (without extension)
   *
   * @return intersection nodes file name
   */
  @SettingsRead(key = "intersectionNodesFileName")
  public String getIntersectionNodesFileName() {
    return intersectionNodesFileName;
  }

  /**
   * Set the intersection nodes file name to use (without extension)
   *
   * @param intersectionNodesFileName to use
   */
  @SettingsWrite(key = "intersectionNodesFileName", level = SettingsKeyLevel.UNCOMMON,
      description = "The name of the file of the intersection nodes, without its extension")
  public void setIntersectionNodesFileName(String intersectionNodesFileName) {
    this.intersectionNodesFileName = intersectionNodesFileName;
  }

  /**
   * The intersection segments file name to use (without extension)
   *
   * @return intersection segments file name
   */
  @SettingsRead(key = "intersectionSegmentsFileName")
  public String getIntersectionSegmentsFileName() {
    return intersectionSegmentsFileName;
  }

  /**
   * Set the intersection segments file name to use (without extension)
   *
   * @param intersectionSegmentsFileName to use
   */
  @SettingsWrite(key = "intersectionSegmentsFileName", level = SettingsKeyLevel.UNCOMMON,
      description = "The name of the file of the intersection link segments, without its extension")
  public void setIntersectionSegmentsFileName(String intersectionSegmentsFileName) {
    this.intersectionSegmentsFileName = intersectionSegmentsFileName;
  }

  /**
   * The intersection movements file name to use (without extension)
   *
   * @return intersection movements file name
   */
  @SettingsRead(key = "intersectionMovementsFileName")
  public String getIntersectionMovementsFileName() {
    return intersectionMovementsFileName;
  }

  /**
   * Set the intersection movements file name to use (without extension)
   *
   * @param intersectionMovementsFileName to use
   */
  @SettingsWrite(key = "intersectionMovementsFileName", level = SettingsKeyLevel.UNCOMMON,
      description = "The name of the file of the intersection movements, without its extension")
  public void setIntersectionMovementsFileName(String intersectionMovementsFileName) {
    this.intersectionMovementsFileName = intersectionMovementsFileName;
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public void logSettings(int level) {
    LOGGER.info(LoggingUtils.settingsHeader("Geometry Network Writer Settings"));
    super.logSettings(level);
    LOGGER.info(LoggingUtils.settingsValue("Persist nodes", isPersistNodes(), level));
    LOGGER.info(LoggingUtils.settingsValue("Persist links", isPersistLinks(), level));
    LOGGER.info(LoggingUtils.settingsValue("Persist link segments", isPersistLinkSegments(), level));
    LOGGER.info(LoggingUtils.settingsValue("Persist intersection nodes", isPersistIntersectionNodes(), level));
    LOGGER.info(LoggingUtils.settingsValue("Persist intersection segments", isPersistIntersectionSegments(), level));
    LOGGER.info(LoggingUtils.settingsValue("Persist intersection movements", isPersistIntersectionMovements(), level));
    LOGGER.info(LoggingUtils.settingsValue("Intersection movement geometry through internal segments",
        isIntersectionMovementGeometryThroughInternalSegments(), level));
    LOGGER.info(LoggingUtils.settingsValue("Persist conjugate network", isPersistConjugateNetwork(), level));
    LOGGER.info(LoggingUtils.settingsValue("Nodes file name", getNodesFileName(), level));
    LOGGER.info(LoggingUtils.settingsValue("Links file name", getLinksFileName(), level));
    LOGGER.info(LoggingUtils.settingsValue("Link segments file name", getLinkSegmentsFileName(), level));
    LOGGER.info(LoggingUtils.settingsValue("Intersection nodes file name", getIntersectionNodesFileName(), level));
    LOGGER.info(LoggingUtils.settingsValue(
        "Intersection segments file name", getIntersectionSegmentsFileName(), level));
    LOGGER.info(LoggingUtils.settingsValue(
        "Intersection movements file name", getIntersectionMovementsFileName(), level));
  }

  /**
   * Reset content
   */
  public void reset() {
    super.reset();
    this.persistConjugate = DEFAULT_PERSIST_CONJUGATE_NETWORK;
    this.linksFileName = DEFAULT_LINKS_FILE_NAME;
    this.linkSegmentsFileName = DEFAULT_LINKSEGMENTS_FILE_NAME;
    this.nodesFileName = DEFAULT_NODES_FILE_NAME;
    this.persistLinks = DEFAULT_PERSIST_LINKS;
    this.persistLinkSegments = DEFAULT_PERSIST_LINKSEGMENTS;
    this.persistNodes = DEFAULT_PERSIST_NODES;
    this.persistIntersectionNodes = DEFAULT_PERSIST_INTERSECTION_NODES;
    this.persistIntersectionSegments = DEFAULT_PERSIST_INTERSECTION_SEGMENTS;
    this.persistIntersectionMovements = DEFAULT_PERSIST_INTERSECTION_MOVEMENTS;
    this.intersectionMovementGeometryThroughInternalSegments =
        DEFAULT_INTERSECTION_MOVEMENT_GEOMETRY_THROUGH_INTERNAL_SEGMENTS;
    this.intersectionNodesFileName = DEFAULT_INTERSECTION_NODES_FILE_NAME;
    this.intersectionSegmentsFileName = DEFAULT_INTERSECTION_SEGMENTS_FILE_NAME;
    this.intersectionMovementsFileName = DEFAULT_INTERSECTION_MOVEMENTS_FILE_NAME;
  }

  /**
   * When set to true a conjugate version of the regular network is created and persisted as well.
   * All files will be prefixed with "conjugate_" to differentiate from the regular files
   *
   * @param flag to indicate choice made
   */
  @SettingsWrite(key = "persistConjugateNetwork", level = SettingsKeyLevel.UNCOMMON,
      description = "Also write the conjugate network, the names of its files starting with conjugate_")
  public void setPersistConjugateNetwork(boolean flag) {
    this.persistConjugate = flag;
  }

  /**
   * Check status of flag regarding persistence of conjugate network
   *
   * @return flag
   */
  @SettingsRead(key = "persistConjugateNetwork")
  public boolean isPersistConjugateNetwork() {
    return persistConjugate;
  }
}
