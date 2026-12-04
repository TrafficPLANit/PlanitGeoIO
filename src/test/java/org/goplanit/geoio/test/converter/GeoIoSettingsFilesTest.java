package org.goplanit.geoio.test.converter;

import org.goplanit.geoio.converter.intermodal.GeometryIntermodalWriterFactory;
import org.goplanit.geoio.converter.intermodal.GeometryIntermodalWriterSettings;
import org.goplanit.geoio.converter.network.GeometryNetworkWriterFactory;
import org.goplanit.geoio.converter.network.GeometryNetworkWriterSettings;
import org.goplanit.geoio.converter.service.GeometryRoutedServicesWriterSettings;
import org.goplanit.geoio.converter.service.GeometryServiceNetworkWriterSettings;
import org.goplanit.geoio.converter.zoning.GeometryZoningReaderSettings;
import org.goplanit.geoio.converter.zoning.GeometryZoningWriterSettings;
import org.goplanit.geoio.util.GeoIoFormat;
import org.goplanit.logging.Logging;
import org.goplanit.utils.geo.PlanitCrsUtils;
import org.goplanit.utils.id.IdMapperType;
import org.goplanit.utils.misc.FileUtils;
import org.goplanit.utils.misc.Pair;
import org.goplanit.utils.settings.SettingsFileContentType;
import org.goplanit.utils.settings.SettingsSource;
import org.goplanit.utils.settings.YamlWriteSettingsSupport;
import org.goplanit.utils.settings.problem.SettingsProblemKind;
import org.goplanit.utils.test.SettingsYamlAssertionUtils;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.logging.Logger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests the settings files of the GeoIO writers and zoning reader: every key read from a file and written out again,
 * the global defaults written out, a reset, the reader's files apart from the writers', stacked files, keys refused,
 * and an intermodal file naming the files of its nested settings
 *
 * @author markr
 */
public class GeoIoSettingsFilesTest {

  /**
   * One kind of reader or writer settings, with its two files: every key not at its default, and the global defaults
   *
   * @param <S> the type of the settings
   */
  private static final class SettingsKind<S extends YamlWriteSettingsSupport> {

    /** makes the settings from sources */
    private final Function<List<SettingsSource>, S> fromYaml;

    /** makes the settings at their defaults */
    private final Supplier<S> atDefaults;

    /** resets the settings */
    private final Consumer<S> reset;

    /** the file setting every key to a value other than its default */
    private final Path everyKeyNotDefaultFile;

    /** the file of every key at its global default */
    private final Path globalDefaultsFile;

    /**
     * Constructor
     *
     * @param fromYaml makes the settings from sources
     * @param atDefaults makes the settings at their defaults
     * @param reset resets the settings
     * @param filesPrefix of the two files in the settings folder
     */
    private SettingsKind(
        Function<List<SettingsSource>, S> fromYaml,
        Supplier<S> atDefaults,
        Consumer<S> reset,
        String filesPrefix) {
      this.fromYaml = fromYaml;
      this.atDefaults = atDefaults;
      this.reset = reset;
      this.everyKeyNotDefaultFile = SETTINGS_DIR.resolve(filesPrefix + "_every_key_not_default.yaml");
      this.globalDefaultsFile = SETTINGS_DIR.resolve(filesPrefix + "_global_defaults.yaml");
    }
  }

  /** the folder of the settings files of each kind, absolute so a relative output directory in them resolves to one */
  private static final Path SETTINGS_DIR = Path.of("src", "test", "resources", "settings").toAbsolutePath();

  /** the header of writer settings */
  private static final String WRITER_HEADER = "planitGeoIoWriterSettings: 1\n";

  /** the header of reader settings */
  private static final String READER_HEADER = "planitGeoIoReaderSettings: 1\n";

  /** each kind of writer and reader settings with its files */
  private static final List<SettingsKind<?>> SETTINGS_KINDS = List.of(
      new SettingsKind<>(GeometryNetworkWriterSettings::createFromYaml,
          GeometryNetworkWriterSettings::new, GeometryNetworkWriterSettings::reset, "geoio_network_writer"),
      new SettingsKind<>(GeometryZoningWriterSettings::createFromYaml,
          GeometryZoningWriterSettings::new, GeometryZoningWriterSettings::reset, "geoio_zoning_writer"),
      new SettingsKind<>(GeometryServiceNetworkWriterSettings::createFromYaml,
          GeometryServiceNetworkWriterSettings::new, GeometryServiceNetworkWriterSettings::reset,
          "geoio_service_network_writer"),
      new SettingsKind<>(GeometryRoutedServicesWriterSettings::createFromYaml,
          GeometryRoutedServicesWriterSettings::new, GeometryRoutedServicesWriterSettings::reset,
          "geoio_routed_services_writer"),
      new SettingsKind<>(GeometryZoningReaderSettings::createFromYaml,
          GeometryZoningReaderSettings::new, GeometryZoningReaderSettings::reset, "geoio_zoning_reader"));

  /** the logger, giving the log output PLANit's format */
  private static Logger LOGGER = null;

  /**
   * A file written in the test folder
   *
   * @param relativePath of the file in the test folder
   * @param text of the file, its header included
   * @return the file
   * @throws IOException when the file cannot be written
   */
  private Path writeFile(String relativePath, String text) throws IOException {
    return FileUtils.writeStringCreatingParentDirectories(tempDir.resolve(relativePath), text);
  }

  /**
   * Verify one kind of settings made from its file of every key not at its default, then reset, writes every key as
   * settings at their defaults do
   *
   * @param <S> the type of the settings
   * @param kind of settings
   * @throws IOException when a file cannot be written or read
   */
  private <S extends YamlWriteSettingsSupport> void resetGivesSettingsAsMadeNew(SettingsKind<S> kind)
      throws IOException {
    SettingsYamlAssertionUtils.assertResetGivesSettingsAsMadeNew(
        kind.fromYaml, kind.reset, kind.everyKeyNotDefaultFile, kind.atDefaults.get(), tempDir);
  }

  /**
   * Create the logger once for all tests of the class
   *
   * @throws Exception when the log file cannot be opened
   */
  @BeforeAll
  public static void setUp() throws Exception {
    if (LOGGER == null) {
      LOGGER = Logging.createLogger(GeoIoSettingsFilesTest.class);
    }
  }

  /** Close the logger after all tests of the class */
  @AfterAll
  public static void tearDown() {
    Logging.closeLogger(LOGGER);
  }

  /** folder for the test files */
  @TempDir
  public Path tempDir;

  /**
   * For each writer and the reader, settings made from the file of every key not at its default write that file again,
   * with every key, with the keys differing from the defaults, and when made again from a file without descriptions
   */
  @Test
  public void fileWrittenAgainBySettingsMadeFromIt() throws IOException {
    for (var kind : SETTINGS_KINDS) {
      SettingsYamlAssertionUtils.assertFileWrittenAgainBySettingsMadeFromIt(
          kind.fromYaml, kind.everyKeyNotDefaultFile, tempDir);
    }
  }

  /** For each writer and the reader, the settings at their defaults write the file of the global defaults */
  @Test
  public void fileWrittenBySettingsAtTheirDefaults() throws IOException {
    for (var kind : SETTINGS_KINDS) {
      SettingsYamlAssertionUtils.assertFileWrittenBySettingsAtTheirDefaults(
          kind.fromYaml, kind.atDefaults.get(), kind.globalDefaultsFile, tempDir);
    }
  }

  /**
   * For each writer and the reader, settings made from the file of every key not at its default and then reset write
   * every key as the settings at their defaults do
   */
  @Test
  public void resetGivesSettingsAsMadeNew() throws IOException {
    for (var kind : SETTINGS_KINDS) {
      resetGivesSettingsAsMadeNew(kind);
    }
  }

  /** The zoning reader's reset also puts back the filter, which no file can set */
  @Test
  public void zoningReaderResetPutsBackTheFilter() {
    var settings = new GeometryZoningReaderSettings();
    settings.setZoneLayerName("sa2");
    settings.setZoneIdField("SA2_CODE");
    settings.setIdMapperType(IdMapperType.XML);
    var filterFactory = GeometryZoningReaderSettings.getFilterFactory();
    settings.setGisFilter(filterFactory.less(filterFactory.property("SA2_CODE"), filterFactory.literal(7000)));

    settings.reset();

    assertNull(settings.getZoneLayerName());
    assertNull(settings.getZoneIdField());
    assertNull(settings.getGisFilter());
    assertEquals(IdMapperType.EXTERNAL_ID, settings.getIdMapperType());
  }

  /**
   * A file of another converter, a reader's file given to a writer, and a writer's file given to the reader are each
   * one problem, of its header
   */
  @Test
  public void filesOfAnotherHeaderRefused() {
    SettingsYamlAssertionUtils.assertThrowsOneSettingsProblem(SettingsProblemKind.WRONG_HEADER,
        () -> GeometryNetworkWriterSettings.createFromYaml(
            List.of(SettingsSource.ofText("planitIoWriterSettings: 1\nfileName: roads.xml\n"))));

    SettingsYamlAssertionUtils.assertThrowsOneSettingsProblem(SettingsProblemKind.WRONG_HEADER,
        () -> GeometryNetworkWriterSettings.createFromYaml(
            List.of(SettingsSource.ofText(READER_HEADER + "zoneLayerName: sa2\n"))));

    SettingsYamlAssertionUtils.assertThrowsOneSettingsProblem(SettingsProblemKind.WRONG_HEADER,
        () -> GeometryZoningReaderSettings.createFromYaml(
            List.of(SettingsSource.ofText(WRITER_HEADER + "persistLinks: false\n"))));
  }

  /** Sources stack in order, the last one giving a key winning */
  @Test
  public void stackedWriterFiles() {
    var settings = GeometryNetworkWriterSettings.createFromYaml(List.of(
        SettingsSource.ofText(WRITER_HEADER + "network:\n  persistLinks: false\n"),
        SettingsSource.ofText(WRITER_HEADER + "network:\n  persistLinks: true\n")));
    assertTrue(settings.isPersistLinks());
  }

  /**
   * A key of another writer, the network writer's layer prefix here, is a problem naming the key for the zoning writer
   */
  @Test
  public void keyOfAnotherWriterRefused() {
    var problem = SettingsYamlAssertionUtils.assertThrowsOneSettingsProblem(SettingsProblemKind.UNKNOWN_KEY,
        () -> GeometryZoningWriterSettings.createFromYaml(
            List.of(SettingsSource.ofText(WRITER_HEADER + "zoning:\n  layerPrefix: road\n"))));
    assertEquals("zoning.layerPrefix", problem.getSubject());
  }

  /**
   * A key given at the other level is a problem naming it: a writer's own key at the top level, and a key every writer
   * shares in a writer's section
   */
  @Test
  public void keyAtTheOtherLevelRefused() {
    for (var keysAndSubject : List.of(Pair.of("persistLinks: false\n", "persistLinks"),
        Pair.of("network:\n  format: SHAPE\n", "network.format"))) {
      var problem = SettingsYamlAssertionUtils.assertThrowsOneSettingsProblem(SettingsProblemKind.UNKNOWN_KEY,
          () -> GeometryNetworkWriterSettings.createFromYaml(
              List.of(SettingsSource.ofText(WRITER_HEADER + keysAndSubject.first()))));
      assertEquals(keysAndSubject.second(), problem.getSubject());
    }
  }

  /** A format that is neither GEOPACKAGE nor SHAPE is a problem naming the key */
  @Test
  public void unknownFormatRefused() {
    var problem = SettingsYamlAssertionUtils.assertThrowsOneSettingsProblem(SettingsProblemKind.UNKNOWN_ENUM_VALUE,
        () -> GeometryNetworkWriterSettings.createFromYaml(
            List.of(SettingsSource.ofText(WRITER_HEADER + "format: KML\n"))));
    assertEquals("format", problem.getSubject());
  }

  /** The network writer made from a file of its own takes the keys of every writer and its own */
  @Test
  public void networkWriterOnItsOwn() throws IOException {
    var file = writeFile("run/network_writer.yaml",
        WRITER_HEADER + "outputDirectory: out\nformat: SHAPE\nnetwork:\n  persistLinks: false\n");
    var settings =
        GeometryNetworkWriterSettings.createFromYaml(List.of(SettingsSource.ofFile(file)));

    assertEquals(tempDir.resolve("run/out"), Path.of(settings.getOutputDirectory()));
    assertEquals(GeoIoFormat.SHAPE, settings.getFormat());
    assertFalse(settings.isPersistLinks());
    assertTrue(settings.isPersistNodes());
  }

  /**
   * The zoning reader made from a file of its own reads the zones of the shape file next to it, in the coordinate
   * reference system of its code, each zone's XML id from the id field
   */
  @Test
  public void zoningReaderOnItsOwn() throws IOException, URISyntaxException {
    var file = writeFile("run/zones.yaml", READER_HEADER + "inputSource: sa2.shp\nzoning:\n  sourceCrs: EPSG:4283\n" +
        "  zoneLayerName: sa2\n  zoneIdField: SA2_CODE\n  idMapperType: XML\n");
    var settings =
        GeometryZoningReaderSettings.createFromYaml(List.of(SettingsSource.ofFile(file)));

    assertEquals(tempDir.resolve("run/sa2.shp"), Path.of(settings.getInputSource().toURI()));
    assertEquals(PlanitCrsUtils.createCoordinateReferenceSystem("EPSG:4283"), settings.getSourceCrs());
    assertEquals("sa2", settings.getZoneLayerName());
    assertEquals("SA2_CODE", settings.getZoneIdField());
    assertEquals(IdMapperType.XML, settings.getIdMapperType());
  }

  /** The zoning reader's filter has no key: a file naming it is a problem naming the key */
  @Test
  public void filterKeyRefused() {
    var problem = SettingsYamlAssertionUtils.assertThrowsOneSettingsProblem(SettingsProblemKind.UNKNOWN_KEY,
        () -> GeometryZoningReaderSettings.createFromYaml(
            List.of(SettingsSource.ofText(READER_HEADER + "zoning:\n  gisFilter: \"SA2_CODE < 7000\"\n"))));
    assertEquals("zoning.gisFilter", problem.getSubject());
  }

  /** A source CRS code naming no coordinate reference system is one problem, of that key */
  @Test
  public void unknownSourceCrsRefused() {
    var problem = SettingsYamlAssertionUtils.assertThrowsOneSettingsProblem(SettingsProblemKind.WRONG_TYPE,
        () -> GeometryZoningReaderSettings.createFromYaml(
            List.of(SettingsSource.ofText(READER_HEADER + "zoning:\n  sourceCrs: EPSG:999999\n"))));
    assertEquals("zoning.sourceCrs", problem.getSubject());
  }

  /** The source CRS is a key of the zoning section: given at the top level, it is a problem naming the key */
  @Test
  public void sourceCrsAtTheTopLevelRefused() {
    var problem = SettingsYamlAssertionUtils.assertThrowsOneSettingsProblem(SettingsProblemKind.UNKNOWN_KEY,
        () -> GeometryZoningReaderSettings.createFromYaml(
            List.of(SettingsSource.ofText(READER_HEADER + "sourceCrs: EPSG:4283\n"))));
    assertEquals("sourceCrs", problem.getSubject());
  }

  /**
   * An intermodal file names the files of its nested settings, a list applied in order, so the keys they share sit in
   * one file each of them names
   */
  @Test
  public void keysSharedByTheNestedSettingsInOneFile() throws IOException {
    writeFile("run/output.yaml", WRITER_HEADER + "outputDirectory: out\n");
    writeFile("run/network.yaml", WRITER_HEADER + "network:\n  persistConjugateNetwork: true\n");
    var file = writeFile("run/geoio.yaml", WRITER_HEADER + "intermodal:\n  network: [output.yaml, network.yaml]\n" +
        "  zoning: output.yaml\n  serviceNetwork: output.yaml\n  routedServices: output.yaml\n");

    var settings =
        GeometryIntermodalWriterSettings.createFromYaml(List.of(SettingsSource.ofFile(file)));

    var outputDirectory = tempDir.resolve("run/out");
    assertEquals(outputDirectory, Path.of(settings.getNetworkSettings().getOutputDirectory()));
    assertEquals(outputDirectory, Path.of(settings.getZoningSettings().getOutputDirectory()));
    assertEquals(outputDirectory, Path.of(settings.getServiceNetworkSettings().getOutputDirectory()));
    assertEquals(outputDirectory, Path.of(settings.getRoutedServicesSettings().getOutputDirectory()));
    assertTrue(settings.getNetworkSettings().isPersistConjugateNetwork());
  }

  /**
   * An intermodal file holds everything in one file: the output folder at its top level, for every writer, and the
   * network writer's own keys inline ("Everything in one file")
   */
  @Test
  public void everythingInOneFile() throws IOException {
    var file = writeFile("run/geoio.yaml",
        WRITER_HEADER + "outputDirectory: out\nintermodal:\n  network:\n    persistConjugateNetwork: true\n");

    var settings =
        GeometryIntermodalWriterSettings.createFromYaml(List.of(SettingsSource.ofFile(file)));

    var outputDirectory = tempDir.resolve("run/out");
    assertEquals(outputDirectory, Path.of(settings.getNetworkSettings().getOutputDirectory()));
    assertEquals(outputDirectory, Path.of(settings.getZoningSettings().getOutputDirectory()));
    assertEquals(outputDirectory, Path.of(settings.getServiceNetworkSettings().getOutputDirectory()));
    assertEquals(outputDirectory, Path.of(settings.getRoutedServicesSettings().getOutputDirectory()));
    assertTrue(settings.getNetworkSettings().isPersistConjugateNetwork());
  }

  /** A key of nested settings, and a section of a type, in an intermodal file are each a problem naming it */
  @Test
  public void keyOrSectionOfNestedSettingsInTheIntermodalFileRefused() {
    for (var keysAndSubject : List.of(Pair.of("persistLinks: false\n", "persistLinks"),
        Pair.of("network:\n  persistLinks: false\n", "network"))) {
      var problem = SettingsYamlAssertionUtils.assertThrowsOneSettingsProblem(SettingsProblemKind.UNKNOWN_KEY,
          () -> GeometryIntermodalWriterSettings.createFromYaml(
              List.of(SettingsSource.ofText(WRITER_HEADER + keysAndSubject.first()))));
      assertEquals(keysAndSubject.second(), problem.getSubject());
    }
  }

  /**
   * Intermodal writer settings whose writers share every top level value, written out, write one file, the writers'
   * own keys inline and no file of a writer, and read back give the same settings ("Written out as one file")
   */
  @Test
  public void intermodalWriterWrittenOutAsOneFile() throws IOException {
    var settings = new GeometryIntermodalWriterSettings();
    settings.getNetworkSettings().setPersistLinks(false);
    settings.getZoningSettings().setPersistVirtualNetwork(false);
    var file = tempDir.resolve("run/geoio.yaml");

    settings.writeToYamlFile(file, SettingsFileContentType.KEYS_DIFFERING_FROM_DEFAULTS, false);

    assertTrue(Files.readAllLines(file).containsAll(List.of("intermodal:", "  network:", "    persistLinks: false")));
    assertFalse(Files.exists(file.resolveSibling("geoio_network.yaml")));
    var readBack =
        GeometryIntermodalWriterSettings.createFromYaml(List.of(SettingsSource.ofFile(file)));
    assertFalse(readBack.getNetworkSettings().isPersistLinks());
    assertFalse(readBack.getZoningSettings().isPersistVirtualNetwork());
  }

  /**
   * Intermodal writer settings whose writers differ in a top level value, written out, write a file naming a file for
   * each of their nested settings, each written next to it, named after it followed by the key, and read back give the
   * same settings ("Written out next to the intermodal file")
   */
  @Test
  public void intermodalWriterWrittenOutWithItsNestedSettings() throws IOException {
    var settings = new GeometryIntermodalWriterSettings();
    settings.getNetworkSettings().setPersistLinks(false);
    settings.getNetworkSettings().setOutputDirectory(tempDir.resolve("roads"));
    settings.getZoningSettings().setPersistVirtualNetwork(false);
    var file = tempDir.resolve("run/geoio.yaml");

    settings.writeToYamlFile(file, SettingsFileContentType.KEYS_DIFFERING_FROM_DEFAULTS, false);

    var lines = Files.readAllLines(file);
    for (var key : List.of("network", "zoning", "serviceNetwork", "routedServices")) {
      var nestedSettingsFileName = "geoio_" + key + ".yaml";
      assertTrue(lines.contains("  " + key + ": " + nestedSettingsFileName), key);
      assertTrue(Files.exists(file.resolveSibling(nestedSettingsFileName)), key);
    }
    var readBack =
        GeometryIntermodalWriterSettings.createFromYaml(List.of(SettingsSource.ofFile(file)));
    assertFalse(readBack.getNetworkSettings().isPersistLinks());
    assertFalse(readBack.getZoningSettings().isPersistVirtualNetwork());
  }

  /** The network and intermodal writers, made from settings made from their files, keep those settings */
  @Test
  public void writersMadeFromTheirFiles() {
    var networkSettings = GeometryNetworkWriterSettings.createFromYaml(
        List.of(SettingsSource.ofText(WRITER_HEADER + "network:\n  persistLinks: false\n")));
    var intermodalSettings = GeometryIntermodalWriterSettings.createFromYaml(
        List.of(SettingsSource.ofText(WRITER_HEADER)));

    assertSame(networkSettings, GeometryNetworkWriterFactory.create(networkSettings).getSettings());
    assertSame(intermodalSettings, GeometryIntermodalWriterFactory.create(intermodalSettings).getSettings());
  }
}
