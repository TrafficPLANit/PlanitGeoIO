package org.goplanit.geoio.test.converter;

import org.goplanit.geoio.converter.intermodal.GeometryIntermodalWriterSettings;
import org.goplanit.geoio.converter.zoning.GeometryZoningReaderSettings;
import org.goplanit.geoio.converter.zoning.GeometryZoningReaderYamlKeyedSettings;
import org.goplanit.geoio.util.GeoIoReaderSettingsSchema;
import org.goplanit.geoio.util.GeoIoWriterSettingsSchema;
import org.goplanit.utils.settings.SettingsCoverage;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Tests that every setting of the GeoIO writers and zoning reader reaches the settings files: every method changing
 * settings is a key, covered by one, passes one on to the nested settings, or is marked as having none
 *
 * @author markr
 */
public class GeoIoSettingsCoverageTest {

  /** the coverage of every settings class the GeoIO writers and zoning reader reach */
  private static final SettingsCoverage COVERAGE =
      SettingsCoverage.of(GeometryIntermodalWriterSettings.class, GeometryZoningReaderSettings.class);

  /** each settings class with keys and methods for code, and the YAML keyed class it extends that holds its keys */
  private static final Map<Class<?>, Class<?>> YAML_KEYED_CLASS_BY_SETTINGS_CLASS =
      Map.of(GeometryZoningReaderSettings.class, GeometryZoningReaderYamlKeyedSettings.class);

  /** Every method changing settings has exactly one marker */
  @Test
  public void everyMethodChangingSettingsHasExactlyOneMarker() {
    assertEquals(List.of(), COVERAGE.findUnmarkedMethodsChangingSettings());
  }

  /** Every getter of nested settings is a section, a file reference, the read of a key, or marked as no key */
  @Test
  public void everyGetterOfNestedSettingsIsMarked() {
    assertEquals(List.of(), COVERAGE.findUnmarkedGettersOfNestedSettings());
  }

  /** Every key has a read of the same key, so settings can be written out */
  @Test
  public void everyKeyHasARead() {
    assertEquals(List.of(), COVERAGE.findKeysWithoutRead());
  }

  /** Every key a convenience is covered by exists, a key of nested settings found through the key naming their file */
  @Test
  public void everyCoveringKeyExists() {
    assertEquals(List.of(), COVERAGE.findUnknownCoveringKeys());
  }

  /**
   * Each settings class with a YAML keyed class extends it directly, declares and overrides no key or section, and
   * its YAML keyed class declares only keys and sections, its reset and its logSettings(int)
   */
  @Test
  public void yamlKeyedClassesHoldOnlyTheKeys() {
    assertEquals(List.of(), SettingsCoverage.findYamlKeyedSplitProblems(YAML_KEYED_CLASS_BY_SETTINGS_CLASS));
  }

  /** Every settings class filling a section of the reader's or writers' files is made from them through its class */
  @Test
  public void everySettingsClassFillingASectionHasCreateFromYaml() {
    assertEquals(List.of(), COVERAGE.findSettingsClassesWithoutCreateFromYaml(GeoIoReaderSettingsSchema.SCHEMA,
        GeoIoWriterSettingsSchema.SCHEMA));
  }
}
