package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.HashMap;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.net.MalformedURLException;
import java.net.URISyntaxException;
import java.time.DateTimeException;
import java.time.format.DateTimeParseException;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class MapConversions_toString_Test {

    /**
     * Converter used for all test cases.
     */
    private Converter converter;

    @BeforeEach
    void setupBeforeEach() {
        // The library provides a constructor that takes a {@link ConverterOptions}
        // instance.  Using a default‑constructed options object gives us the standard
        // set of built‑in conversions.
//         converter = new Converter(new ConverterOptions());
    }

    private static Stream<Arguments> provideGeneralMapCases() {
        return Stream.of(Arguments.of("Map contains the key `value`", mapOf("value", "simple string"), "simple string"), Arguments.of("Map contains a `date` key", mapOf("date", "2023-08-15"), "2023-08-15"), Arguments.of("Map contains a `time` key", mapOf("time", "13:45:30"), "13:45:30"), Arguments.of("Map contains a `zone` key", mapOf("zone", "Europe/Paris"), "Europe/Paris"), Arguments.of("Map provides separate `year`, `month`, `day` entries", mapOf("year", 2022, "month", 12, "day", 31), "2022-12-31"), Arguments.of("Map contains `epochMillis`", mapOf("epochMillis", 1693401600000L), "2023-08-30T00:00:00Z"), Arguments.of("Map contains a UUID string", mapOf("UUID", "123e4567-e89b-12d3-a456-426614174000"), "123e4567-e89b-12d3-a456-426614174000"), Arguments.of("Map contains a `class` entry", mapOf("class", "java.lang.Integer"), "java.lang.Integer"), Arguments.of("Map mimics a Throwable with message and causeMessage", mapOf("message", "Top level", "causeMessage", "Root cause"), "Top level (caused by Root cause)"), Arguments.of("Input is not a map – plain string", null, "Just a plain string"));
    }

    private static Stream<Arguments> provideTimeCompositionCases() {
        return Stream.of(Arguments.of("Compose LocalTime from hour/minute/second", mapOf("hour", 14, "minute", 30, "second", 15), "14:30:15"), Arguments.of("Compose LocalTime with nanos", mapOf("hour", 9, "minute", 5, "second", 7, "nanos", 123456789L), "09:05:07.123456789"));
    }

    private static Stream<Arguments> provideOffsetCases() {
        return Stream.of(Arguments.of("Negative hour offset without minutes", mapOf("offsetHour", -5, "offsetMinute", 0), "-05:00"), Arguments.of("Positive hour offset with minutes", mapOf("offsetHour", 2, "offsetMinute", 45), "+02:45"));
    }

    private static Stream<Arguments> provideLocaleCases() {
        return Stream.of(Arguments.of("Language and country", mapOf("language", "en", "country", "US"), "en_US"), Arguments.of("Language, script and country", mapOf("language", "sr", "script", "Latn", "country", "RS"), "sr_Latn_RS"), Arguments.of("Language, country and variant", mapOf("language", "de", "country", "DE", "variant", "POSIX"), "de_DE_POSIX"));
    }

    /**
     * When the source object is already a {@link String}, the method should return it unchanged.
     */
    @Test
    void toString_givenString_returnsSameString() {
        // given
        String source = "Hello, World!";
        // when
        String result = MapConversions.toString(source, converter);
        // then
        assertEquals(source, result);
    }

    /**
     * When the source object is a {@link Map} that contains a {@code "value"} entry,
     * the entry should be converted to {@link String} using the {@link Converter}.
     */
    @Test
    void toString_givenMapWithValue_convertsValueToString() {
        // given
        Map<String, Object> source = new HashMap<>();
        // Integer that should become "42"
        source.put("value", 42);
        // when
        String result = MapConversions.toString(source, converter);
        // then
        assertEquals("42", result);
    }

    /**
     * When the source map does not contain a {@code "value"} key, the conversion cannot be performed
     * and the method should return {@code null}.
     */
    @Test
    void toString_givenMapWithoutValue_returnsNull() {
        // given
        // empty map
        Map<String, Object> source = new HashMap<>();
        // when
        String result = MapConversions.toString(source, converter);
        // then
        assertNull(result);
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("provideGeneralMapCases")
    void toString_generalMapCases(String description, Map<String, Object> map, String expected) {
        assertEquals(expected, MapConversions.toString(map, converter));
    }

    @Test
    void toString_plainString_notMap() {
        String source = "Just a plain string";
        assertEquals("Just a plain string", MapConversions.toString(source, converter));
    }

    @Test
    void toString_nullInput_returnsLiteralNull() {
        assertEquals("null", MapConversions.toString(null, converter));
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("provideTimeCompositionCases")
    void toString_timeComposition(String description, Map<String, Object> map, String expected) {
        assertEquals(expected, MapConversions.toString(map, converter));
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("provideOffsetCases")
    void toString_offsetHandling(String description, Map<String, Object> map, String expected) {
        assertEquals(expected, MapConversions.toString(map, converter));
    }

    @Test
    void toString_uuidFromBits() {
        Map<String, Object> map = mapOf("mostSigBits", 0L, "leastSigBits", 1L);
        assertEquals("00000000-0000-0000-0000-000000000001", MapConversions.toString(map, converter));
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("provideLocaleCases")
    void toString_localeConstruction(String description, Map<String, Object> map, String expected) {
        assertEquals(expected, MapConversions.toString(map, converter));
    }

    @Test
    void toString_uriHandling() {
        Map<String, Object> map = mapOf("URI", "http://example.com/path?query=1");
        assertEquals("http://example.com/path?query=1", MapConversions.toString(map, converter));
    }

    @Test
    void toString_urlHandling() {
        Map<String, Object> map = mapOf("URL", "https://example.org");
        assertEquals("https://example.org", MapConversions.toString(map, converter));
    }

    @Test
    void toString_messageOnly() {
        Map<String, Object> map = mapOf("message", "Standalone message");
        assertEquals("Standalone message", MapConversions.toString(map, converter));
    }

    @Test
    void toString_valuePrecedence() {
        Map<String, Object> map = mapOf("value", "primary", "date", "2023-01-01");
        assertEquals("primary", MapConversions.toString(map, converter));
    }

    @Test
    void toString_numericValue() {
        Map<String, Object> map = mapOf("value", 12345);
        assertEquals("12345", MapConversions.toString(map, converter));
    }

    @Test
    void toString_nullConverter_throwsNPE() {
        Map<String, Object> map = mapOf("value", "test");
        assertThrows(NullPointerException.class, () -> MapConversions.toString(map, null));
    }

    @Test
    void toString_invalidDate_throwsDateTimeParseException() {
        Map<String, Object> map = mapOf("date", "2023-02-30");
        assertThrows(DateTimeParseException.class, () -> MapConversions.toString(map, converter));
    }

    @Test
    void toString_invalidTime_throwsDateTimeParseException() {
        Map<String, Object> map = mapOf("time", "25:61:00");
        assertThrows(DateTimeParseException.class, () -> MapConversions.toString(map, converter));
    }

    @Test
    void toString_epochMillisNonNumeric_throwsNumberFormatException() {
        Map<String, Object> map = mapOf("epochMillis", "notANumber");
        assertThrows(NumberFormatException.class, () -> MapConversions.toString(map, converter));
    }

    @Test
    void toString_malformedUuid_throwsIllegalArgumentException() {
        Map<String, Object> map = mapOf("UUID", "invalid-uuid-format");
        assertThrows(IllegalArgumentException.class, () -> MapConversions.toString(map, converter));
    }

    @Test
    void toString_uuidBitsNonNumeric_throwsNumberFormatException() {
        Map<String, Object> map = mapOf("mostSigBits", "abc", "leastSigBits", "def");
        assertThrows(NumberFormatException.class, () -> MapConversions.toString(map, converter));
    }

    @Test
    void toString_offsetHourOutOfRange_throwsDateTimeException() {
        Map<String, Object> map = mapOf("offsetHour", 20, "offsetMinute", 0);
        assertThrows(DateTimeException.class, () -> MapConversions.toString(map, converter));
    }

    @Test
    void toString_offsetMinuteOutOfRange_throwsDateTimeException() {
        Map<String, Object> map = mapOf("offsetHour", 5, "offsetMinute", 70);
        assertThrows(DateTimeException.class, () -> MapConversions.toString(map, converter));
    }

    @Test
    void toString_localeMissingLanguage_throwsIllegalArgumentException() {
        Map<String, Object> map = mapOf("country", "US");
        assertThrows(IllegalArgumentException.class, () -> MapConversions.toString(map, converter));
    }

    @Test
    void toString_malformedUrl_throwsMalformedURLException() {
        Map<String, Object> map = mapOf("URL", "ht!tp://bad_url");
        assertThrows(MalformedURLException.class, () -> MapConversions.toString(map, converter));
    }

    @Test
    void toString_malformedUri_throwsURISyntaxException() {
        Map<String, Object> map = mapOf("URI", "http://[invalid]");
        assertThrows(URISyntaxException.class, () -> MapConversions.toString(map, converter));
    }

    @SafeVarargs
    private static Map<String, Object> mapOf(Object... keyVals) {
        Map<String, Object> map = new HashMap<>();
        for (int i = 0; i < keyVals.length; i += 2) {
            String key = (String) keyVals[i];
            Object val = keyVals[i + 1];
            map.put(key, val);
        }
        return map;
    }
}