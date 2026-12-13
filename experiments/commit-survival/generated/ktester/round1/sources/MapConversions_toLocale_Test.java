package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class MapConversions_toLocale_Test {

    @Mock
    Converter // mock of the Converter used by MapConversions
    converter;

    @BeforeEach
    void setupBeforeEach() {
        // Reset mock before each test to avoid cross‑test interference
        reset(converter);
    }

    /**
     * Helper that makes the mocked {@code Converter} simply return the supplied value
     * when asked to convert a {@code String} to {@code String}.  This mimics the
     * identity conversion used by the production code.
     */
    private void stubStringConversion() {
        // lenient + any() matches both non‑null strings and null
        lenient().when(converter.convert(any(), eq(String.class))).thenAnswer(invocation -> invocation.getArgument(0));
    }

    /**
     * Helper that makes the mocked {@code Converter} return the upper‑cased version
     *  of any {@code String} argument.
     */
    private void stubUpperCaseConversion() {
        lenient().when(converter.convert(any(), eq(String.class))).thenAnswer(invocation -> ((String) invocation.getArgument(0)).toUpperCase());
    }

    private static Stream<Arguments> positiveBuilderScenarios() {
        return Stream.of(Arguments.of(Map.of("language", "en"), new Locale.Builder().setLanguage("en").build()), Arguments.of(Map.of("language", "en", "country", "US"), new Locale.Builder().setLanguage("en").setRegion("US").build()), Arguments.of(Map.of("language", "sr", "script", "Latn", "variant", "POSIX"), new Locale.Builder().setLanguage("sr").setScript("Latn").setVariant("POSIX").build()), Arguments.of(Map.of("language", "zh", "country", "CN", "script", "Hans", "variant", "POSIX"), new Locale.Builder().setLanguage("zh").setRegion("CN").setScript("Hans").setVariant("POSIX").build()));
    }

    @Test
    void toLocale_WithAllComponents_ShouldBuildCorrectLocale() {
        stubStringConversion();
        Map<String, String> map = new HashMap<>();
        map.put("language", "en");
        map.put("country", "US");
        map.put("script", "Latn");
        map.put("variant", "POSIX");
        Locale expected = new Locale.Builder().setLanguage("en").setRegion("US").setScript("Latn").setVariant("POSIX").build();
        Locale actual = MapConversions.toLocale(map, converter);
        assertEquals(expected, actual);
    }

    @Test
    void toLocale_WithOnlyLanguage_ShouldBuildLocaleWithLanguageOnly() {
        stubStringConversion();
        Map<String, String> map = new HashMap<>();
        // French, no country/script/variant
        map.put("language", "fr");
        Locale expected = new Locale.Builder().setLanguage("fr").build();
        Locale actual = MapConversions.toLocale(map, converter);
        assertEquals(expected, actual);
    }

    @Test
    void toLocale_WithInvalidLanguage_ShouldThrowIllegalArgumentException() {
        stubStringConversion();
        Map<String, String> map = new HashMap<>();
        // not a well‑formed ISO language code
        map.put("language", "en1");
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> MapConversions.toLocale(map, converter));
        assertTrue(ex.getMessage().contains("Locale language"));
    }

    @Test
    void toLocale_WithInvalidCountry_ShouldThrowIllegalArgumentException() {
        stubStringConversion();
        Map<String, String> map = new HashMap<>();
        map.put("language", "en");
        // illegal region code
        map.put("country", "U$");
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> MapConversions.toLocale(map, converter));
        assertTrue(ex.getMessage().contains("Locale region"));
    }

    @Test
    void toLocale_WithEmptyLanguage_ShouldDelegateToFromMap() {
        stubStringConversion();
        Map<String, String> map = new HashMap<>();
        // No "language" key – triggers the fallback path
        map.put("country", "DE");
        map.put("script", "Latn");
        map.put("variant", "POSIX");
        Locale actual = MapConversions.toLocale(map, converter);
        assertNotNull(actual);
        assertEquals("", actual.getLanguage());
        assertEquals("DE", actual.getCountry());
        assertEquals("Latn", actual.getScript());
        assertEquals("POSIX", actual.getVariant());
    }

    @Test
    void toLocale_WithLanguageAndCountry_ShouldBuildLocaleWithRegion() {
        stubStringConversion();
        Map<String, String> map = Map.of("language", "en", "country", "US");
        Locale expected = new Locale.Builder().setLanguage("en").setRegion("US").build();
        Locale actual = MapConversions.toLocale(map, converter);
        assertEquals(expected, actual);
    }

    @Test
    void toLocale_WithLanguageScriptVariant_ShouldBuildFullLocale() {
        stubStringConversion();
        Map<String, String> map = Map.of("language", "sr", "script", "Latn", "variant", "POSIX");
        Locale expected = new Locale.Builder().setLanguage("sr").setScript("Latn").setVariant("POSIX").build();
        Locale actual = MapConversions.toLocale(map, converter);
        assertEquals(expected, actual);
    }

    @Test
    void toLocale_WithAllFieldsPresent_ShouldBuildCorrectLocale() {
        stubStringConversion();
        Map<String, String> map = Map.of("language", "zh", "country", "CN", "script", "Hans", "variant", "POSIX");
        Locale expected = new Locale.Builder().setLanguage("zh").setRegion("CN").setScript("Hans").setVariant("POSIX").build();
        Locale actual = MapConversions.toLocale(map, converter);
        assertEquals(expected, actual);
    }

    @Test
    void toLocale_WithMissingLanguageKey_ShouldDelegateToFromMap() {
        stubStringConversion();
        Map<String, String> map = new HashMap<>();
        // No "language" entry at all – also triggers fallback
        map.put("country", "US");
        map.put("script", "Latn");
        map.put("variant", "POSIX");
        Locale actual = MapConversions.toLocale(map, converter);
        assertNotNull(actual);
        assertEquals("", actual.getLanguage());
        assertEquals("US", actual.getCountry());
        assertEquals("Latn", actual.getScript());
        assertEquals("POSIX", actual.getVariant());
    }

    @Test
    void toLocale_WithInvalidScript_ShouldThrowIllegalArgumentException() {
        stubStringConversion();
        Map<String, String> map = Map.of(// script must be four‑letter code
        "language", // script must be four‑letter code
        "en", "script", "123");
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> MapConversions.toLocale(map, converter));
        assertTrue(ex.getMessage().contains("Locale script"));
    }

    @Test
    void toLocale_WithInvalidVariant_ShouldThrowIllegalArgumentException() {
        stubStringConversion();
        Map<String, String> map = Map.of("language", "en", "variant", "@@@");
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> MapConversions.toLocale(map, converter));
        assertTrue(ex.getMessage().contains("Locale variant"));
    }

    @Test
    void toLocale_WithNullMapArgument_ShouldThrowNullPointerException() {
        // No conversion is required – we deliberately do NOT stub
        assertThrows(NullPointerException.class, () -> MapConversions.toLocale(null, converter));
    }

    @Test
    void toLocale_WithNonMapSource_ShouldThrowClassCastException() {
        // No conversion is required – we deliberately do NOT stub
        List<String> notAMap = List.of("en");
        assertThrows(ClassCastException.class, () -> MapConversions.toLocale(notAMap, converter));
    }

    @Test
    void toLocale_WithUpperCaseConverter_ShouldUseConvertedValues() {
        // every string will be upper‑cased before builder receives it
        stubUpperCaseConversion();
        Map<String, String> map = Map.of("language", "en", "country", "us", "script", "latn", "variant", "posix");
        // Expected Locale after conversion: language "EN", region "US", script "LATN", variant "POSIX"
        Locale expected = new Locale.Builder().setLanguage("EN").setRegion("US").setScript("LATN").setVariant("POSIX").build();
        Locale actual = MapConversions.toLocale(map, converter);
        assertEquals(expected, actual);
    }

    @ParameterizedTest(name = "toLocale positive scenario {index}")
    @MethodSource("positiveBuilderScenarios")
    void toLocale_PositiveScenarios_MapToLocale(Map<String, String> input, Locale expected) {
        stubStringConversion();
        Locale actual = MapConversions.toLocale(input, converter);
        assertEquals(expected, actual);
    }
}
