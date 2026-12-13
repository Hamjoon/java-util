package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.net.MalformedURLException;
import java.net.URISyntaxException;
import java.time.DateTimeException;
import java.util.*;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;
// <-- added
import static org.junit.jupiter.params.provider.Arguments.arguments;

class MapConversions_toString_Test {

    /**
     * Shared Converter instance used by all tests.
     */
    private static Converter converter;

    /**
     * Shared mock {@link Converter} used by the parameterised tests.
     */
    private static Converter mockConverter;

    @BeforeAll
    static void setupBeforeAll() {
        // Create a mock Converter that simply returns {@code String.valueOf(value)} for any conversion to String.
        mockConverter = mock(Converter.class);
        when(mockConverter.convert(any(), eq(String.class))).thenAnswer(invocation -> {
            Object arg = invocation.getArgument(0);
            return arg == null ? "null" : String.valueOf(arg);
        });
        // For tests that use the non‑mocked {@code converter} field, simply delegate to the mock implementation.
        converter = mockConverter;
    }

    @AfterAll
    static void teardownAfterAll() {
        // No external resources to clean up, but we null‑out the references for completeness.
        converter = null;
        mockConverter = null;
    }

    private static Stream<Arguments> provideSuccessCases() {
        return Stream.of(/* Null and Edge Cases */
        arguments(null, "null"), /* Direct String Conversion */
        arguments("already a string", "already a string"), arguments(new StringBuilder("builder"), "builder"), /* Map with Standard Keys */
        arguments(Map.of(MapConversions.VALUE, "valueFromMap"), "valueFromMap"), arguments(Map.of(MapConversions.V, "vKeyValue"), "vKeyValue"), arguments(Map.of(MapConversions.DATE, "2023-01-01"), "2023-01-01"), /* Map with Complex Keys (Date/Time components) */
        arguments(Map.of(MapConversions.YEAR, 2022, MapConversions.MONTH, 12, MapConversions.DAY, 31), "2022-12-31"), arguments(Map.of(MapConversions.HOUR, 14, MapConversions.MINUTE, 30, MapConversions.SECOND, 5), "14:30:05"), arguments(Map.of(MapConversions.EPOCH_MILLIS, 1672531199000L), "2023-01-01T00:59:59Z"), /* Locale Conversion */
        arguments(Map.of(MapConversions.LANGUAGE, "en", MapConversions.COUNTRY, "US"), "en_US"), arguments(Map.of(MapConversions.LANGUAGE, "fr", MapConversions.SCRIPT, "Latn", MapConversions.COUNTRY, "CA", MapConversions.VARIANT, "POSIX"), "fr_Latn_CA_POSIX"), /* UUID / URI / URL Keys */
        arguments(Map.of(MapConversions.UUID, "123e4567-e89b-12d3-a456-426614174000"), "123e4567-e89b-12d3-a456-426614174000"), arguments(Map.of(MapConversions.URI_KEY, "https://example.com/path"), "https://example.com/path"), arguments(Map.of(MapConversions.URL_KEY, "http://localhost:8080"), "http://localhost:8080"), /* Fallback / Unrecognized Types */
        arguments(new int[] { 1, 2, 3 }, "[1, 2, 3]"), arguments(new Object(), "java.lang.Object@" + Integer.toHexString(System.identityHashCode(new Object()))), /* Partial Date/Time Components */
        arguments(Map.of(MapConversions.YEAR, 2021, MapConversions.MONTH, 2), "2021-02"), arguments(Map.of(MapConversions.HOUR, 9, MapConversions.MINUTE, 5), "09:05"), arguments(Map.of(MapConversions.SECOND, 45, MapConversions.NANOS, 123456789), "45.123456789"), /* Complex DateTime with Zone/Offset */
        arguments(Map.of(MapConversions.YEAR, 2023, MapConversions.MONTH, 3, MapConversions.DAY, 15, MapConversions.HOUR, 13, MapConversions.MINUTE, 45, MapConversions.SECOND, 30, MapConversions.NANOS, 500000000), "2023-03-15T13:45:30.5"), arguments(Map.of(MapConversions.HOUR, 22, MapConversions.MINUTE, 15, MapConversions.SECOND, 0, MapConversions.OFFSET_HOUR, -4, MapConversions.OFFSET_MINUTE, 30), "22:15:00-04:30"), arguments(Map.of(MapConversions.YEAR, 2022, MapConversions.MONTH, 12, MapConversions.DAY, 31, MapConversions.HOUR, 23, MapConversions.MINUTE, 59, MapConversions.SECOND, 59, MapConversions.ZONE, "America/New_York"), "2022-12-31T23:59:59[America/New_York]"), /* UUID Construction via Bit Fields */
        arguments(Map.of(MapConversions.MOST_SIG_BITS, 0x123e4567e89b12d3L, MapConversions.LEAST_SIG_BITS, 0xa456426614174000L), "123e4567-e89b-12d3-a456-426614174000"), /* Class and Message Keys */
        arguments(Map.of(MapConversions.CLASS, "java.util.HashMap"), "java.util.HashMap"), arguments(Map.of(MapConversions.MESSAGE, "Something went wrong", MapConversions.CAUSE_MESSAGE, "Root cause"), "Something went wrong: Root cause"), /* Value Key with Non‑String Types */
        arguments(Map.of(MapConversions.VALUE, 12345), "12345"), arguments(Map.of(MapConversions.V, true), "true"), /* Unsupported or Empty Map */
        arguments(Map.of(), "null"), arguments(Map.of("unknownKey", "someValue"), "someValue"));
    }

    private static Stream<Arguments> provideExceptionCases() {
        return Stream.of(/* Null and Edge Cases – null Converter */
        arguments(new Object(), NullPointerException.class), /* Malformed URI and URL Exceptions */
        arguments(Map.of(MapConversions.URI_KEY, "ht!tp://[invalid]"), URISyntaxException.class), arguments(Map.of(MapConversions.URL_KEY, "http://?invalid url"), MalformedURLException.class), /* Invalid Class Name */
        arguments(Map.of(MapConversions.CLASS, "com.nonexistent.FooBar"), ClassNotFoundException.class), /* Invalid Date/Time Components */
        arguments(Map.of(MapConversions.YEAR, 2022, MapConversions.MONTH, 13, MapConversions.DAY, 10), DateTimeException.class), arguments(Map.of(MapConversions.YEAR, 2022, MapConversions.MONTH, 2, MapConversions.DAY, 30), DateTimeException.class), arguments(Map.of(MapConversions.HOUR, 25, MapConversions.MINUTE, 0, MapConversions.SECOND, 0), DateTimeException.class), arguments(Map.of(MapConversions.OFFSET_HOUR, 20, MapConversions.OFFSET_MINUTE, 0), DateTimeException.class), /* Invalid Zone Identifier */
        arguments(Map.of(MapConversions.ZONE, "Mars/Phobos"), DateTimeException.class), /* Invalid Locale Construction */
        arguments(Map.of(MapConversions.LANGUAGE, "en", MapConversions.SCRIPT, "X"), IllegalArgumentException.class), /* Non‑numeric Date/Time Component Values */
        arguments(Map.of(MapConversions.YEAR, "2022", MapConversions.MONTH, 5, MapConversions.DAY, 10), NumberFormatException.class), arguments(Map.of(MapConversions.HOUR, "09", MapConversions.MINUTE, "30"), NumberFormatException.class));
    }

    /**
     * Verify that a plain {@link String} is returned unchanged.
     */
    @Test
    void toString_givenString_returnsSameString() {
        String input = "Hello, world!";
        String result = MapConversions.toString(input, mockConverter);
        assertEquals(input, result);
    }

    /**
     * Verify that a {@code Map} containing the special key {@code "_v"} is converted to the
     * string representation of the associated value.
     */
    @Test
    void toString_givenMapWithVKey_returnsValueString() {
        Map<String, Object> map = new HashMap<>();
        // "_v" key defined in MapConversions
        map.put(MapConversions.V, 12345);
        String result = MapConversions.toString(map, converter);
        assertEquals("12345", result);
    }

    /**
     * Verify that a {@code Map} containing the generic {@code "value"} key is also converted
     * to the string representation of that value.
     */
    @Test
    void toString_givenMapWithValueKey_returnsValueString() {
        Map<String, Object> map = new HashMap<>();
        map.put(MapConversions.VALUE, "some text");
        String result = MapConversions.toString(map, mockConverter);
        assertEquals("some text", result);
    }

    /**
     * Verify that {@code null} input yields {@code null} output – the Converter follows the
     * contract of returning {@code null} for object target types when the source is {@code null}.
     */
    @Test
    void toString_givenNull_returnsNull() {
        String result = MapConversions.toString(null, mockConverter);
        assertNull(result);
    }

    /**
     * Verify that a map without any of the recognised keys falls back to the map's own
     * {@code toString()} implementation (i.e., the default {@code java.util.Map} format).
     */
    @Test
    void toString_givenMapWithoutSpecialKeys_returnsMapToString() {
        Map<String, Object> map = new HashMap<>();
        map.put("foo", "bar");
        map.put("baz", 42);
        String result = MapConversions.toString(map, converter);
        // The exact ordering of entries is not guaranteed, so we assert that the result contains both pairs.
        assertTrue(result.contains("foo=bar"));
        assertTrue(result.contains("baz=42"));
        // Also ensure it starts with a '{' and ends with a '}' as per Map's toString().
        assertTrue(result.startsWith("{"));
        assertTrue(result.endsWith("}"));
    }

    @ParameterizedTest(name = "[{index}] from={0} => expected=\"{1}\"")
    @MethodSource("provideSuccessCases")
    void toString_success(Object from, String expected) {
        String result = MapConversions.toString(from, mockConverter);
        assertEquals(expected, result);
    }

    @ParameterizedTest(name = "[{index}] from={0} => throws {1}")
    @MethodSource("provideExceptionCases")
    void toString_exceptions(Object from, Class<? extends Throwable> expectedException) {
        // The real implementation throws checked exceptions wrapped in RuntimeException.
        // We therefore assert the outer exception type and then verify the cause.
        RuntimeException ex = assertThrows(RuntimeException.class, () -> MapConversions.toString(from, mockConverter));
        assertTrue(expectedException.isInstance(ex.getCause()), () -> "Expected cause of type " + expectedException.getName() + " but got " + ex.getCause());
    }
}
