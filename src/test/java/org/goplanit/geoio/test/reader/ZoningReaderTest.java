package org.goplanit.geoio.test.reader;

import org.geotools.api.referencing.crs.CoordinateReferenceSystem;
import org.goplanit.geoio.converter.zoning.GeometryZoningReader;
import org.goplanit.geoio.converter.zoning.GeometryZoningReaderFactory;
import org.goplanit.geoio.converter.zoning.GeometryZoningReaderSettings;
import org.goplanit.geoio.converter.zoning.GeometryZoningWriterFactory;
import org.goplanit.geoio.converter.zoning.GeometryZoningWriterSettings;
import org.goplanit.geoio.util.GeoIoFormat;
import org.goplanit.geoio.util.GeoIoReaderUtils;
import org.goplanit.io.converter.zoning.PlanitZoningWriterFactory;
import org.goplanit.logging.Logging;
import org.goplanit.network.MacroscopicNetwork;
import org.goplanit.utils.exceptions.PlanItRunTimeException;
import org.goplanit.utils.geo.PlanitCrsUtils;
import org.goplanit.utils.id.IdGenerator;
import org.goplanit.utils.id.IdMapperType;
import org.goplanit.utils.locale.CountryNames;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.xmlunit.builder.Input;
import org.xmlunit.matchers.CompareMatcher;

import java.nio.file.Path;
import java.util.List;
import java.util.logging.Logger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ZoningReaderTest {

  private static Logger LOGGER = null;

  private static final String RESOURCE_PATH = Path.of("src","test","resources").toAbsolutePath().toString();

  private static final String TRAVEL_ZONE_PATH =
      Path.of(RESOURCE_PATH,"reader_test","travel_zones").toAbsolutePath().toString();

  private static final String TRAVEL_ZONE_SHAPE_PATH =
      Path.of(TRAVEL_ZONE_PATH, "input", "tz21_combined.shp").toAbsolutePath().toString();

  private static final CoordinateReferenceSystem NSW_LAMBERT_CRS =
      PlanitCrsUtils.createCoordinateReferenceSystem("EPSG:8058");

  /** the field of the travel zones shape file holding each zone's id */
  private static final String TRAVEL_ZONE_ID_FIELD = "tz21_code";

  /** the layer of the travel zones shape file holding the zones */
  private static final String TRAVEL_ZONE_LAYER = "tz21_combined";

  /**
   * A zoning reader of the travel zones shape file, filtered to the zones whose id is below 7000
   *
   * @param zoneIdField the zone id field to read
   * @param zoneLayerName the layer to read
   * @return the reader, not read yet
   */
  private static GeometryZoningReader createFilteredTravelZonesReader(String zoneIdField, String zoneLayerName) {
    var zoningReader = GeometryZoningReaderFactory.create(TRAVEL_ZONE_SHAPE_PATH, NSW_LAMBERT_CRS);
    zoningReader.getSettings().setZoneIdField(zoneIdField);
    zoningReader.getSettings().setZoneLayerName(zoneLayerName);
    var ff = GeometryZoningReaderSettings.getFilterFactory();
    zoningReader.getSettings().setGisFilter(ff.less(ff.property(TRAVEL_ZONE_ID_FIELD), ff.literal(7000)));
    return zoningReader;
  }

  /**
   * Create the logger, once
   */
  @BeforeAll
  public static void setUp() throws Exception {
    if (LOGGER == null) {
      LOGGER = Logging.createLogger(ZoningReaderTest.class);
    }
  }

  /**
   * Restart the ids before each test, so the zoning read gets the ids of a fresh run, as the reference has, whichever
   * test ran before
   */
  @BeforeEach
  public void resetIds() {
    IdGenerator.reset();
  }

  /**
   * Reading the travel zones shape file, filtered to the Sydney GMA by zone id, gives 3378 OD zones, written out as
   * the PLANit zoning reference
   */
  @Test
  @DisplayName("Verify parsing of zoning shape works properly")
  public void testZoningReader() {
    var zoningReader = createFilteredTravelZonesReader(TRAVEL_ZONE_ID_FIELD, TRAVEL_ZONE_LAYER);
    // transplant external ids onto PLANit XML ids
    zoningReader.getSettings().setIdMapperType(IdMapperType.XML);
    var zoning = zoningReader.read();

    assertNotNull(zoning, "Zoning should not be null");
    Assertions.assertEquals(3378, zoning.getOdZones().size(),
        "Number of OD zones does not match expected");

    final String PLANIT_REF_PATH = Path.of(TRAVEL_ZONE_PATH, "reference","zoning.xml").toAbsolutePath().toString();
    final String PLANIT_OUTPUT_PATH = TRAVEL_ZONE_PATH;
    var writer = PlanitZoningWriterFactory.create(PLANIT_OUTPUT_PATH, zoningReader.getReferenceNetwork());
    writer.getSettings().setRemoveDanglingZones(false);
    writer.write(zoning);

    // compare produced PLANit zoning in its entirety
    org.hamcrest.MatcherAssert.assertThat(
        Input.fromFile(
            Path.of(PLANIT_OUTPUT_PATH,"zoning.xml").toAbsolutePath().toString()),
        CompareMatcher.isSimilarTo(Input.fromFile(PLANIT_REF_PATH))
            .ignoreWhitespace()
            .normalizeWhitespace()
            .ignoreComments());
  }

  /**
   * A layer the shape file does not have gives a zoning without zones, with a warning, rather than an exception
   */
  @Test
  public void testMissingLayerGivesNoZones() {
    var zoningReader = createFilteredTravelZonesReader(TRAVEL_ZONE_ID_FIELD, "no_such_layer");

    var zoning = zoningReader.read();

    assertEquals(0, zoning.getOdZones().size());
  }

  /**
   * A zone feature without a value in the zone id field makes no zone: with an id field the shape file does not have,
   * no feature has an id, so the zoning has no zones
   */
  @Test
  public void testZoneFeaturesWithoutIdMakeNoZones() {
    var zoningReader = createFilteredTravelZonesReader("no_such_field", TRAVEL_ZONE_LAYER);

    var zoning = zoningReader.read();

    assertEquals(0, zoning.getOdZones().size());
  }

  /**
   * Zones written as GeoPackages by the GeoIO zoning writer read back as just as many zones: the writer gives each kind
   * of zone geometry, polygon and multi polygon, a GeoPackage of its own, holding one table named as the file
   */
  @Test
  public void testZonesReadFromGeoPackage(@TempDir Path outputDir) {
    var fromShapeFile = createFilteredTravelZonesReader(TRAVEL_ZONE_ID_FIELD, TRAVEL_ZONE_LAYER).read();
    var writer = GeometryZoningWriterFactory.create(outputDir.toString(), CountryNames.AUSTRALIA);
    writer.getSettings().setFormat(GeoIoFormat.GEOPACKAGE);
    writer.getSettings().setDestinationCoordinateReferenceSystem(NSW_LAMBERT_CRS);
    writer.getSettings().setPersistVirtualNetwork(false);
    writer.write(fromShapeFile);

    int zonesRead = 0;
    for (var geometryType : List.of("polygon", "multipolygon")) {
      var table = GeometryZoningWriterSettings.DEFAULT_OD_ZONES_FILE_NAME + "_" + geometryType;
      var geoPackage = GeoIoReaderUtils.createTablePath(outputDir, table, GeoIoFormat.GEOPACKAGE);
      if (geoPackage.toFile().exists()) {
        var zoningReader = GeometryZoningReaderFactory.create(geoPackage.toString(), NSW_LAMBERT_CRS);
        zoningReader.getSettings().setZoneIdField("ext_id");
        zoningReader.getSettings().setZoneLayerName(table);
        zonesRead += zoningReader.read().getOdZones().size();
      }
    }

    assertEquals(fromShapeFile.getOdZones().size(), zonesRead);
  }

  /** A file that is neither a shape file nor a GeoPackage is refused */
  @Test
  public void testOtherFileRefused() {
    var zoningReader = createFilteredTravelZonesReader(TRAVEL_ZONE_ID_FIELD, TRAVEL_ZONE_LAYER);
    zoningReader.getSettings().setInputSource(Path.of(TRAVEL_ZONE_PATH, "input", "zones.csv").toString());

    assertThrows(PlanItRunTimeException.class, zoningReader::read);
  }
}

