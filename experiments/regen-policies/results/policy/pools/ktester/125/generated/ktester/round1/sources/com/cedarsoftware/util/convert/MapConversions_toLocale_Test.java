package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.*;
import java.util.stream.Stream;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
// <-- added
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
class MapConversions_toLocale_Test {

    /**
     * shared Converter instance used by all tests
     */
    private static Converter converter;

    @BeforeAll
    static void setupBeforeAll() {
        // Converter can be instantiated with default options.
//         converter = new Converter();
    }

    @AfterAll
    static void teardownAfterAll() {
        // Release the static reference.
        converter = null;
    }

    /**
     * Helper to create a map with the given entries
     */
    private static Map<String, String> mapOf(String... keyValues) {
        Map<String, String> map = new HashMap<>();
        for (int i = 0; i < keyValues.length; i += 2) {
            map.put(keyValues[i], keyValues[i + 1]);
        }
        return map;
    }

    private static Stream<Arguments> validLocaleProvider() {
        return Stream.of(// language only
        arguments(mapOf("language", "fr"), new Locale.Builder().setLanguage("fr").build()), // language + country
        arguments(mapOf("language", "en", "country", "GB"), new Locale.Builder().setLanguage("en").setRegion("GB").build()), // language + script
        arguments(mapOf("language", "sr", "script", "Cyrl"), new Locale.Builder().setLanguage("sr").setScript("Cyrl").build()), // language + variant
        arguments(mapOf("language", "de", "variant", "POSIX"), new Locale.Builder().setLanguage("de").setVariant("POSIX").build()), // all fields present
        arguments(mapOf("language", "en", "country", "US", "script", "Latn", "variant", "POSIX"), new Locale.Builder().setLanguage("en").setRegion("US").setScript("Latn").setVariant("POSIX").build()), // optional fields empty – only language should survive
        arguments(mapOf("language", "en", "country", "", "script", "", "variant", ""), new Locale.Builder().setLanguage("en").build()), // null optional fields – same as above
        arguments(mapOf("language", "en", "country", null, "script", null, "variant", null), new Locale.Builder().setLanguage("en").build()), // mixed valid + empty optional fields
        arguments(mapOf("language", "en", "country", "US", "script", "", "variant", null), new Locale.Builder().setLanguage("en").setRegion("US").build()), // extra unrelated entries are ignored
        arguments(mapOf("language", "fr", "extraKey1", "value1", "extraKey2", "value2"), new Locale.Builder().setLanguage("fr").build()));
    }

    private static Stream<Arguments> illegalArgumentProvider() {
        return Stream.of(// invalid language
        arguments(mapOf("language", "123"), "Locale language '123' invalid."), // invalid country
        arguments(mapOf("language", "en", "country", "1234"), "Locale region '1234' invalid."), // invalid script
        arguments(mapOf("language", "en", "script", "123"), "Locale script '123' invalid."), // invalid variant (non‑empty illegal string)
        arguments(mapOf("language", "en", "variant", "!!!"), "Locale variant '!!!' invalid."), // script error after a valid country – script error dominates
        arguments(mapOf("language", "en", "country", "US", "script", "123"), "Locale script '123' invalid."), // variant error after a valid script
        arguments(mapOf("language", "en", "script", "Latn", "variant", "!!!"), "Locale variant '!!!' invalid."));
    }

    private static Stream<Arguments> fallbackProvider() {
        return Stream.of(// language key present but empty
        arguments(mapOf("language", "", "country", "US", "script", "Latn", "variant", "POSIX")), // language key missing entirely
        arguments(mapOf("country", "US", "script", "Latn", "variant", "POSIX")), // language whitespace only
        arguments(mapOf("language", "   ", "country", "US")));
    }

    private static Converter identityConverter() {
        Converter mock = mock(Converter.class);
        when(mock.convert(any(), eq(String.class))).thenAnswer(invocation -> invocation.getArgument(0));
        return mock;
    }

    private static Converter trimmingConverter() {
        Converter mock = mock(Converter.class);
        when(mock.convert(any(), eq(String.class))).thenAnswer(invocation -> {
            Object arg = invocation.getArgument(0);
            return arg == null ? null : arg.toString().trim();
        });
        return mock;
    }

    private static Converter throwingConverter() {
        Converter mock = mock(Converter.class);
        when(mock.convert(any(), eq(String.class))).thenThrow(new RuntimeException("conversion failed"));
        return mock;
    }

    /**
     * Helper to create a map with mixed‑type values (used for the “non‑String values” test).
     */
    private static Map<String, Object> mapOfMixed(Object... keyValues) {
        Map<String, Object> map = new HashMap<>();
        for (int i = 0; i < keyValues.length; i += 2) {
            map.put((String) keyValues[i], keyValues[i + 1]);
        }
        return map;
    }

    @Test
    void toLocale_languageOnly() {
        @SuppressWarnings("unchecked")
        Map<String, String> map = (Map<String, String>) (Map<?, ?>) mapOf("language", "en");
        Locale result = MapConversions.toLocale(map, converter);
        assertEquals(Locale.ENGLISH, result);
    }

    @Test
    void toLocale_languageAndCountry() {
        @SuppressWarnings("unchecked")
        Map<String, String> map = (Map<String, String>) (Map<?, ?>) mapOf("language", "en", "country", "US");
        Locale result = MapConversions.toLocale(map, converter);
        assertEquals(Locale.US, result);
    }

    @Test
    void toLocale_languageAndScript() {
        @SuppressWarnings("unchecked")
        Map<String, String> map = (Map<String, String>) (Map<?, ?>) mapOf("language", "sr", "script", "Latn");
        Locale result = MapConversions.toLocale(map, converter);
        Locale expected = new Locale.Builder().setLanguage("sr").setScript("Latn").build();
        assertEquals(expected, result);
    }

    @Test
    void toLocale_languageAndVariant() {
        @SuppressWarnings("unchecked")
        Map<String, String> map = (Map<String, String>) (Map<?, ?>) mapOf("language", "en", "variant", "POSIX");
        Locale result = MapConversions.toLocale(map, converter);
        Locale expected = new Locale.Builder().setLanguage("en").setVariant("POSIX").build();
        assertEquals(expected, result);
    }

    @Test
    void toLocale_fullSpecification() {
        @SuppressWarnings("unchecked")
        Map<String, String> map = (Map<String, String>) (Map<?, ?>) mapOf("language", "zh", "country", "CN", "script", "Hans", "variant", "POSIX");
        Locale result = MapConversions.toLocale(map, converter);
        Locale expected = new Locale.Builder().setLanguage("zh").setRegion("CN").setScript("Hans").setVariant("POSIX").build();
        assertEquals(expected, result);
    }

    @Test
    void toLocale_invalidLanguageThrows() {
        @SuppressWarnings("unchecked")
        Map<String, String> map = (Map<String, String>) (Map<?, ?>) mapOf("language", "invalid-lang", "country", "US");
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> MapConversions.toLocale(map, converter));
        assertTrue(ex.getMessage().contains("Locale language"));
    }

    @Test
    void toLocale_emptyLanguageFallsBackToFromMap() {
        // When language is empty the method delegates to the private fromMap().
        @SuppressWarnings("unchecked")
        Map<String, String> map = (Map<String, String>) (Map<?, ?>) mapOf("country", "US", "script", "Latn");
        Locale result = MapConversions.toLocale(map, converter);
        // The root locale (empty language) is represented by Locale.ROOT
        assertEquals(Locale.ROOT, result);
    }

    @ParameterizedTest(name = "[{index}] valid map {0}")
    @MethodSource("validLocaleProvider")
    void toLocale_validConversions(Map<String, Object> rawMap, Locale expected) {
        @SuppressWarnings("unchecked")
        Map<String, String> map = (Map<String, String>) (Map<?, ?>) rawMap;
        Locale result = MapConversions.toLocale(map, converter);
        assertEquals(expected, result);
    }

    @ParameterizedTest(name = "[{index}] illegal map {0}")
    @MethodSource("illegalArgumentProvider")
    void toLocale_illegalArguments(Map<String, Object> rawMap, String expectedMessageFragment) {
        @SuppressWarnings("unchecked")
        Map<String, String> map = (Map<String, String>) (Map<?, ?>) rawMap;
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> MapConversions.toLocale(map, converter));
        assertTrue(ex.getMessage().contains(expectedMessageFragment));
    }

    @ParameterizedTest(name = "[{index}] fallback map {0}")
    @MethodSource("fallbackProvider")
    void toLocale_fallbackToFromMap(Map<String, Object> rawMap) {
        @SuppressWarnings("unchecked")
        Map<String, String> map = (Map<String, String>) (Map<?, ?>) rawMap;
        Locale result = MapConversions.toLocale(map, converter);
        // The fallback builds a Locale without a language – i.e. the root locale.
        assertEquals("", result.getLanguage(), "Language must be empty after fallback");
        if (rawMap.containsKey("country")) {
            assertEquals(String.valueOf(rawMap.get("country")), result.getCountry(), "Country should be taken from the map");
        }
        if (rawMap.containsKey("script")) {
            assertEquals(String.valueOf(rawMap.get("script")), result.getScript(), "Script should be taken from the map");
        }
        if (rawMap.containsKey("variant")) {
            assertEquals(String.valueOf(rawMap.get("variant")), result.getVariant(), "Variant should be taken from the map");
        }
    }

    @Test
    void toLocale_nullFromArgument() {
        assertThrows(NullPointerException.class, () -> MapConversions.toLocale(null, converter));
    }

    @Test
    void toLocale_nullConverterArgument() {
        @SuppressWarnings("unchecked")
        Map<String, String> map = (Map<String, String>) (Map<?, ?>) mapOf("language", "en");
        assertThrows(NullPointerException.class, () -> MapConversions.toLocale(map, null));
    }

    @Test
    void toLocale_fromNotAMap() {
        assertThrows(ClassCastException.class, () -> MapConversions.toLocale("not a map", converter));
    }

    @Test
    void toLocale_mapWithNonStringValues() {
        // The map contains an Integer and a Boolean – the identity converter will return them unchanged,
        // causing a ClassCastException when the result is assigned to a String variable.
        Map<String, Object> raw = mapOfMixed("language", 123, "country", true);
        @SuppressWarnings("unchecked")
        Map<String, String> map = (Map<String, String>) (Map<?, ?>) raw;
        assertThrows(ClassCastException.class, () -> MapConversions.toLocale(map, converter));
    }

    @Test
    void toLocale_customTrimmingConverter_success() {
        Converter trim = trimmingConverter();
        @SuppressWarnings("unchecked")
        Map<String, String> map = (Map<String, String>) (Map<?, ?>) mapOf("language", "  en  ", "country", "  US  ", "script", "  Latn  ", "variant", "  POSIX  ");
        Locale result = MapConversions.toLocale(map, trim);
        Locale expected = new Locale.Builder().setLanguage("en").setRegion("US").setScript("Latn").setVariant("POSIX").build();
        assertEquals(expected, result);
    }

    @Test
    void toLocale_customTrimmingConverter_invalidLanguage() {
        Converter trim = trimmingConverter();
        @SuppressWarnings("unchecked")
        Map<String, String> map = (Map<String, String>) (Map<?, ?>) mapOf("language", "  123  ");
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> MapConversions.toLocale(map, trim));
        assertTrue(ex.getMessage().contains("Locale language '123' invalid."));
    }

    @Test
    void toLocale_converterThrowsRuntimeException_isPropagated() {
        Converter bad = throwingConverter();
        @SuppressWarnings("unchecked")
        Map<String, String> map = (Map<String, String>) (Map<?, ?>) mapOf("language", "en", "country", "US");
        RuntimeException ex = assertThrows(RuntimeException.class, () -> MapConversions.toLocale(map, bad));
        assertEquals("conversion failed", ex.getMessage());
    }

    @ParameterizedTest(name = "[{index}] identity converter with map {0}")
    @MethodSource("validLocaleProvider")
    void toLocale_usingIdentityConverterMock(Map<String, Object> rawMap, Locale expected) {
        @SuppressWarnings("unchecked")
        Map<String, String> map = (Map<String, String>) (Map<?, ?>) rawMap;
        Locale result = MapConversions.toLocale(map, identityConverter());
        assertEquals(expected, result);
    }

    @ParameterizedTest(name = "[{index}] identity converter illegal map {0}")
    @MethodSource("illegalArgumentProvider")
    void toLocale_usingIdentityConverterMock_illegal(Map<String, Object> rawMap, String expectedMessageFragment) {
        @SuppressWarnings("unchecked")
        Map<String, String> map = (Map<String, String>) (Map<?, ?>) rawMap;
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> MapConversions.toLocale(map, identityConverter()));
        assertTrue(ex.getMessage().contains(expectedMessageFragment));
    }
}