package org.goplanit.geoio.test.integration;

import org.goplanit.geoio.util.GeoIoFormat;
import org.goplanit.network.MacroscopicNetwork;
import org.goplanit.network.transport.TransportModelNetworkImpl;
import org.goplanit.utils.geo.PlanitJtsCrsUtils;
import org.goplanit.utils.id.IdMapperType;
import org.goplanit.converter.intermodal.IntermodalConverterFactory;
import org.goplanit.converter.network.NetworkConverterFactory;
import org.goplanit.converter.service.ServiceNetworkConverterFactory;
import org.goplanit.converter.zoning.ZoningConverterFactory;
import org.goplanit.geoio.converter.intermodal.GeometryIntermodalWriterFactory;
import org.goplanit.geoio.converter.network.GeometryNetworkWriter;
import org.goplanit.geoio.converter.network.GeometryNetworkWriterFactory;
import org.goplanit.geoio.converter.service.GeometryRoutedServicesWriterFactory;
import org.goplanit.geoio.converter.service.GeometryServiceNetworkWriterFactory;
import org.goplanit.geoio.converter.zoning.GeometryZoningWriterFactory;
import org.goplanit.io.converter.intermodal.PlanitIntermodalReaderFactory;
import org.goplanit.io.converter.network.PlanitNetworkReader;
import org.goplanit.io.converter.network.PlanitNetworkReaderFactory;
import org.goplanit.io.converter.service.PlanitServiceNetworkReaderFactory;
import org.goplanit.io.converter.zoning.PlanitZoningReaderFactory;
import org.goplanit.io.converter.zoning.PlanitZoningReaderSettings;
import org.goplanit.logging.Logging;
import org.goplanit.utils.id.IdGenerator;
import org.goplanit.utils.locale.CountryNames;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.nio.file.Path;
import java.util.logging.Logger;

import org.goplanit.geoio.util.GeoIoAssertionUtils;
import static org.goplanit.geoio.util.NetworkOutputAssertionUtils.assertIntersectionNodeAndSegmentRowCounts;
import static org.goplanit.geoio.util.NetworkOutputAssertionUtils.assertNodeLinkAndLinkSegmentRowCounts;
import static org.goplanit.geoio.util.NetworkOutputAssertionUtils.assertPersistedNodeLinkAndLinkSegmentRowCounts;
import static org.goplanit.geoio.util.ZoningOutputAssertionUtils.assertPersistedConnectoidRowCounts;
import static org.junit.jupiter.api.Assertions.fail;

/**
 * JUnit test cases for the converters provided in the PlanitGeoIO format. This is currently not so much a test but more
 * of an example on how to setup a simple GIS exporter for a PLANit saved network with or without services.
 * <p>
 *   Change the input or output path to persist either the Sydney or Melbourne network, respectively
 * </p>
 * 
 * @author markr
 *
 */
public class GeoIoStandardConvertersTest {

  /** the logger */
  private static Logger LOGGER = null;

  private static final Path TEST_CASE_PATH =
      Path.of("src","test","resources");

  private static final String PROJECT_PATH =
      Path.of(TEST_CASE_PATH.toString(),"converter_test").toString();

  /* the files in this location were originally sourced from PLANitGtfs converter test output in
  (src/test/resources/testcases/melbourne). Its network and zoning input there come from PLANitOSM reference output in
  (src/test/resources/planit/melbourne/osm_intermodal_no_services_bb), with intersections from OSM traffic signals */
  private static final String MELBOURNE_INPUT_PATH =
      Path.of(PROJECT_PATH, "input", "melbourne").toString();

  /* the files in this location were originally sourced from PLANitGtfs converter test output in
  (src/test/resources/testcases/sydney). Its network and zoning input there come from PLANitOSM reference output in
  (src/test/resources/planit/sydney/osm_intermodal_no_services_access_egress_attach), with intersections from OSM
  traffic signals */
  private static final String SYDNEY_INPUT_PATH =
      Path.of(PROJECT_PATH, "input", "sydney").toString();

  /* the files in this location were originally sourced from PLANitGtfs converter test output in
  src/test/resources/testcases/grid10x10/reference */
  private static final String GRID10x10_INPUT_PATH =
      Path.of(PROJECT_PATH, "input", "grid10x10").toString();
  private static final String MELBOURNE_SHAPE_OUTPUT_PATH =
      Path.of(PROJECT_PATH, "outputs","melbourne","shape").toString();
  private static final String MELBOURNE_GPKG_OUTPUT_PATH =
      Path.of(PROJECT_PATH, "outputs","melbourne","gpkg").toString();
  private static final String SYDNEY_OUTPUT_PATH =
      Path.of(PROJECT_PATH, "outputs","sydney").toString();
  private static final String GRID10x10_OUTPUT_PATH =
      Path.of(PROJECT_PATH, "outputs","grid10x10").toString();
  private static final String GRID10x10_REFERENCE_PATH =
      Path.of(PROJECT_PATH, "reference", "grid10x10", "network").toString();

  /** absolute coordinate tolerance when comparing GIS files with their reference */
  private static final double GIS_COORDINATE_TOLERANCE = 1e-6;

/**
 * Test reading a PLANit zoning in native format and then writing results in Shape file form
 */
  private void runPlanit2GeoIOMelbourneZoningAndNetworkConverter(GeoIoFormat format) {
    /* PLANit network */
    var network = PlanitNetworkReaderFactory.create(MELBOURNE_INPUT_PATH).read();

    /* PLANit zoning reader */
    var reader = PlanitZoningReaderFactory.create(
            new PlanitZoningReaderSettings(MELBOURNE_INPUT_PATH), network);

    String outputPath = format == GeoIoFormat.GEOPACKAGE ?
            MELBOURNE_GPKG_OUTPUT_PATH : MELBOURNE_SHAPE_OUTPUT_PATH;
    var geometryNetworkWriter =
        GeometryNetworkWriterFactory.create(outputPath, CountryNames.AUSTRALIA);
    geometryNetworkWriter.getSettings().setDestinationCoordinateReferenceSystem(
        PlanitJtsCrsUtils.DEFAULT_GEOGRAPHIC_CRS);

    // FORMAT - NETWORK
    geometryNetworkWriter.getSettings().setFormat(format);

    geometryNetworkWriter.write(network);
    assertNodeLinkAndLinkSegmentRowCounts(network, Path.of(outputPath), "", format);

    /* writer */
    var geometryZoningWriter = GeometryZoningWriterFactory.create(outputPath, CountryNames.AUSTRALIA);
    geometryZoningWriter.getSettings().setDestinationCoordinateReferenceSystem(
        PlanitJtsCrsUtils.DEFAULT_GEOGRAPHIC_CRS);

    // FORMAT - ZONING
    geometryZoningWriter.getSettings().setFormat(format);

    /* also persist virtual network, i.e., the relation between zones and connectoids, including the virtual
    edges/edge segments */
    geometryZoningWriter.getSettings().setPersistVirtualNetwork(true);
    /* make sure virtual network is populated by constructing integrated transport model network */
    new TransportModelNetworkImpl(network, reader.read()).
        integrateTransportNetworkViaConnectoids(false);

    /* convert */
    ZoningConverterFactory.create(reader, geometryZoningWriter).convert();
  }

  /**
   * Create the logger, once
   */
  @BeforeAll
  public static void setUp() throws Exception {
    if (LOGGER == null) {
      LOGGER = Logging.createLogger(GeoIoStandardConvertersTest.class);
    } 
  }

  /**
   * Close the logger and reset the id generator
   */
  @AfterAll
  public static void tearDown() {
    Logging.closeLogger(LOGGER);
    IdGenerator.reset();
  }
  
  /**
   * Test that reading a PLANit network in native format and then writing results in Shape file form
   */
  @Test
  public void planit2GeoIODefaultMelbourneNetworkConverterTest() {
    try {

      /* reader */
      PlanitNetworkReader planitReader = PlanitNetworkReaderFactory.create();
      planitReader.getSettings().setInputDirectory(MELBOURNE_INPUT_PATH);
      
      /* writer */
      GeometryNetworkWriter geometryWriter =
          GeometryNetworkWriterFactory.create(MELBOURNE_GPKG_OUTPUT_PATH, CountryNames.AUSTRALIA);
      geometryWriter.getSettings().setPersistIntersectionNodes(true);
      geometryWriter.getSettings().setPersistIntersectionSegments(true);

      /* convert */
      NetworkConverterFactory.create(planitReader, geometryWriter).convert();

      /* id mapping based on XML, easier to read (and knowing XML ids are unique in this case*/
      geometryWriter.setIdMapperType(IdMapperType.XML);

      var network = (MacroscopicNetwork) PlanitNetworkReaderFactory.create(MELBOURNE_INPUT_PATH).read();
      assertNodeLinkAndLinkSegmentRowCounts(network, Path.of(MELBOURNE_GPKG_OUTPUT_PATH), "", GeoIoFormat.GEOPACKAGE);
      assertIntersectionNodeAndSegmentRowCounts(network, Path.of(MELBOURNE_GPKG_OUTPUT_PATH), GeoIoFormat.GEOPACKAGE);

    } catch (Exception e) {
      LOGGER.severe(e.getMessage());
      e.printStackTrace();
      fail("testPlanit2GeoIOShapeNetworkConverter");
    }
  }

  /**
   * Test that reading a PLANit network in native format and then writing results in Shape file form using
   * a cartesian CRS
   */
  @Test
  public void planit2GeoIODefaultGrid10x10NetworkConverterTest() {
    try {

      /* reader */
      PlanitNetworkReader planitReader = PlanitNetworkReaderFactory.create();
      planitReader.getSettings().setInputDirectory(GRID10x10_INPUT_PATH);

      /* writer */
      GeometryNetworkWriter geometryWriter = GeometryNetworkWriterFactory.create(GRID10x10_OUTPUT_PATH);
      geometryWriter.getSettings().setDestinationCoordinateReferenceSystem(PlanitJtsCrsUtils.CARTESIANCRS);

      /* convert */
      NetworkConverterFactory.create(planitReader, geometryWriter).convert();
      geometryWriter.setIdMapperType(IdMapperType.ID);

      assertNodeLinkAndLinkSegmentRowCounts(
          PlanitNetworkReaderFactory.create(GRID10x10_INPUT_PATH).read(),
          Path.of(GRID10x10_OUTPUT_PATH),
          "",
          GeoIoFormat.GEOPACKAGE);
      GeoIoAssertionUtils.assertGeometryFilesSimilar(
          GRID10x10_OUTPUT_PATH, GRID10x10_REFERENCE_PATH, GIS_COORDINATE_TOLERANCE);

    } catch (Exception e) {
      LOGGER.severe(e.getMessage());
      e.printStackTrace();
      fail("testPlanit2GeoIOShapeGrid10x10NetworkConverter");
    }
  }

  /**
   * Test that reading a PLANit network in native format and then writing results in Shape file form
   */
  @Test
  public void planit2GeoIODefaultSydneyNetworkConverterTest() {
    try {

      /* reader */
      PlanitNetworkReader planitReader = PlanitNetworkReaderFactory.create();
      planitReader.getSettings().setInputDirectory(SYDNEY_INPUT_PATH);

      /* writer */
      GeometryNetworkWriter geometryWriter =
          GeometryNetworkWriterFactory.create(SYDNEY_OUTPUT_PATH, CountryNames.AUSTRALIA);
      geometryWriter.getSettings().setPersistIntersectionNodes(true);
      geometryWriter.getSettings().setPersistIntersectionSegments(true);

      /* convert */
      NetworkConverterFactory.create(planitReader, geometryWriter).convert();

      /* id mapping based on XML, easier to read (and knowing XML ids are unique in this case*/
      geometryWriter.setIdMapperType(IdMapperType.XML);

      var network = (MacroscopicNetwork) PlanitNetworkReaderFactory.create(SYDNEY_INPUT_PATH).read();
      assertNodeLinkAndLinkSegmentRowCounts(network, Path.of(SYDNEY_OUTPUT_PATH), "", GeoIoFormat.GEOPACKAGE);
      assertIntersectionNodeAndSegmentRowCounts(network, Path.of(SYDNEY_OUTPUT_PATH), GeoIoFormat.GEOPACKAGE);

    } catch (Exception e) {
      LOGGER.severe(e.getMessage());
      e.printStackTrace();
      fail("testPlanit2GeoIOShapeNetworkConverterSydney");
    }
  }

  /**
   * Test that reading a PLANit network in native format and then writing results in Shape file form
   */
  @Test
  public void planit2GeoIODefaultMelbourneServiceNetworkConverterTest() {
    try {
      /* service network reader */
      var planitReader = PlanitServiceNetworkReaderFactory.create(
          MELBOURNE_INPUT_PATH, PlanitNetworkReaderFactory.create(MELBOURNE_INPUT_PATH).read());

      /* writer */
      var geometryWriter = GeometryServiceNetworkWriterFactory.create(
              MELBOURNE_GPKG_OUTPUT_PATH, CountryNames.AUSTRALIA);

      /* id mapping based on XML, easier to read (and knowing XML ids are unique in this case*/
      geometryWriter.setIdMapperType(IdMapperType.XML);

      /* convert */
      ServiceNetworkConverterFactory.create(planitReader, geometryWriter).convert();

      //todo used as an example rather than test

    } catch (Exception e) {
      LOGGER.severe(e.getMessage());
      e.printStackTrace();
      fail("testPlanit2GeoIOShapeServiceNetworkConverter");
    }
  }

  /**
   * Test reading a PLANit network and zoning in native format and then writing results in Shape file form
   */
  @Test
  public void planit2GeoIOShapeMelbourneZoningAndNetworkConverterTest() {
    try {
      runPlanit2GeoIOMelbourneZoningAndNetworkConverter(GeoIoFormat.SHAPE);
      //todo: add in assertions, now we just test if it runs and produces results
    } catch (Exception e) {
      LOGGER.severe(e.getMessage());
      e.printStackTrace();
      fail("testPlanit2GeoIOShapeZoningConverter");
    }
  }

  /**
   * Test reading a PLANit network and zoning in native format and then writing results in Geopackage file form
   */
  @Test
  public void planit2GeoIOGeopackageMelbourneZoningAndNetworkConverterTest() {
    try {
      runPlanit2GeoIOMelbourneZoningAndNetworkConverter(GeoIoFormat.GEOPACKAGE);
      //todo: add in assertions, now we just test if it runs and produces results
    } catch (Exception e) {
      LOGGER.severe(e.getMessage());
      e.printStackTrace();
      fail("testPlanit2GeoIOShapeZoningConverter");
    }
  }

  /**
   * Test reading a PLANit routed services in native format and then writing results in Shape file form
   */
  @Test
  public void planit2GeoIODefaultMelbourneRoutedServicesConverterTest() {
    try {
      /* PLANit reader */
      var reader = PlanitIntermodalReaderFactory.create(MELBOURNE_INPUT_PATH);
      var result = reader.readWithServices();

      /* GEO writer */
      var geometryWriter = GeometryRoutedServicesWriterFactory.create(
              MELBOURNE_GPKG_OUTPUT_PATH, CountryNames.AUSTRALIA);

      /* persist */
      geometryWriter.write(result.fourth());

      //todo add assertions...

    } catch (Exception e) {
      LOGGER.severe(e.getMessage());
      e.printStackTrace();
      fail("testPlanit2GeoIOShapeRoutedServicesConverter");
    }
  }

  /** Test reading a complete PLANit network, zoning, service network, and routed services and then write
   * results in Shape file form using
   * intermodal writer
   * */
  @Test
  public void planit2GeoIODefaultMelbourneIntermodalNetworkZoningConverterTest() {
    try {

      /* reader */
      var planitReader = PlanitIntermodalReaderFactory.create();
      planitReader.getSettings().setInputDirectory(MELBOURNE_INPUT_PATH);

      /* writer */
      var geometryWriter = GeometryIntermodalWriterFactory.create(MELBOURNE_GPKG_OUTPUT_PATH, CountryNames.AUSTRALIA);

      /* persist connectoids as well */
      geometryWriter.getSettings().getZoningSettings().setPersistVirtualNetwork(true);

      /* id mapping based on XML, easier to read (and knowing XML ids are unique in this case*/
      geometryWriter.setIdMapperType(IdMapperType.XML);

      /* read, then write, keeping what was read to check the files against */
      var result = planitReader.readWithServices();
      geometryWriter.writeWithServices(result.first(), result.second(), result.third(), result.fourth());

      assertPersistedNodeLinkAndLinkSegmentRowCounts(result.first(), geometryWriter.getSettings().getNetworkSettings());
      assertPersistedConnectoidRowCounts(result.second(), geometryWriter.getSettings().getZoningSettings());

    } catch (Exception e) {
      LOGGER.severe(e.getMessage());
      e.printStackTrace();
      fail("testPlanit2GeoIOShapeIntermodalNetworkZoningConverter");
    }
  }

}