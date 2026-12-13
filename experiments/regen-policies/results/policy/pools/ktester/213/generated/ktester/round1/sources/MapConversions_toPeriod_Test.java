package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.time.*;
import java.util.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class MapConversions_toPeriod_Test {

    private static Converter converter;

    @BeforeAll
    static void setupBeforeAll() {
        // The Converter now requires a ConverterOptions instance.
        // Using the default options constructor provides the standard configuration.
//         converter = new Converter(new ConverterOptions());
    }

    @AfterAll
    static void teardownAfterAll() {
        // Release the static converter reference
        converter = null;
    }

    /**
     * Supplies all test cases required by the specification.
     */
    private static Stream<Arguments> provideToPeriodCases() {
        // Helper map builders for cases where we need a mutable map (e.g., null values)
        Map<String, Object> mapWithNullValue = new HashMap<>();
        mapWithNullValue.put(MapConversions.PERIOD, null);
        Map<String, Object> mapWithPeriodAndValue = new HashMap<>();
        mapWithPeriodAndValue.put(MapConversions.PERIOD, Period.of(2, 0, 0));
        mapWithPeriodAndValue.put(MapConversions.VALUE, "P3Y");
        Map<String, Object> mapWithValueCharSeq = new HashMap<>();
        mapWithValueCharSeq.put(MapConversions.VALUE, new StringBuilder("P2Y"));
        Map<String, Object> mapWithLegacyPeriod = new HashMap<>();
        mapWithLegacyPeriod.put(MapConversions.V, Period.ofWeeks(3));
        Map<String, Object> mapWithLegacyString = new HashMap<>();
        mapWithLegacyString.put(MapConversions.V, "P4W");
        Map<String, Object> mapWithInvalidType = new HashMap<>();
        mapWithInvalidType.put(MapConversions.PERIOD, 12345);
        Map<String, Object> mapWithBoolean = new HashMap<>();
        mapWithBoolean.put(MapConversions.VALUE, true);
        Map<String, Object> emptyMap = new HashMap<>();
        return Stream.of(// 1. Source is already a Period instance
        Arguments.of("Already a Period instance", Period.of(2, 3, 4), converter, Period.of(2, 3, 4)), // 2. Map contains the key "period" whose value is a Period
        Arguments.of("Map with key 'period' holding a Period", Map.of(MapConversions.PERIOD, Period.of(1, 0, 0)), converter, Period.of(1, 0, 0)), // 3. Map contains the key "value" with an ISO‑8601 period string
        Arguments.of("Map with key 'value' holding a period string", Map.of(MapConversions.VALUE, "P1Y2M3D"), converter, Period.of(1, 2, 3)), // 4. Legacy key "_v" with a period string (weeks)
        Arguments.of("Map with legacy key '_v' holding a weeks string", mapWithLegacyString, converter, Period.ofWeeks(4)), // 5. Plain ISO‑8601 period string
        Arguments.of("Plain period string", "P5D", converter, Period.ofDays(5)), // 6. CharSequence (StringBuilder) containing a period string
        Arguments.of("StringBuilder containing period", new StringBuilder("P6M"), converter, Period.ofMonths(6)), // 7. Null source
        Arguments.of("Null source", null, converter, null), // 8. Unsupported source type (Integer)
        Arguments.of("Unsupported Integer source", 12345, converter, IllegalArgumentException.class), // 9. Map with both 'period' (Period) and 'value' (String) – key order matters
        Arguments.of("Map with both 'period' and 'value' – period wins", mapWithPeriodAndValue, converter, Period.of(2, 0, 0)), // 10. Map where 'value' holds a CharSequence
        Arguments.of("Map with 'value' holding CharSequence", mapWithValueCharSeq, converter, Period.ofYears(2)), // 11. Legacy key "_v" maps directly to a Period instance
        Arguments.of("Legacy key '_v' holding a Period", mapWithLegacyPeriod, converter, Period.ofWeeks(3)), // 12. Empty map – should fail
        Arguments.of("Empty map", emptyMap, converter, IllegalArgumentException.class), // 13. Map with 'period' key but null value – should propagate null
        Arguments.of("Map with 'period' key and null value", mapWithNullValue, converter, null), // 14. CharSequence that does not conform to ISO‑8601
        Arguments.of("Invalid period string in CharSequence", new StringBuilder("NotAPeriod"), converter, IllegalArgumentException.class), // 15. Duration is not a valid source for Period
        Arguments.of("Duration source (invalid)", Duration.ofHours(5), converter, IllegalArgumentException.class), // 16. Null converter argument
        Arguments.of("Null converter argument", Period.of(1, 2, 3), null, NullPointerException.class), // 17. Map with recognized key but unsupported value type (Integer)
        Arguments.of("Map with 'period' key holding Integer", mapWithInvalidType, converter, IllegalArgumentException.class), // 18. Map with 'value' key holding Boolean (unsupported)
        Arguments.of("Map with 'value' key holding Boolean", mapWithBoolean, converter, IllegalArgumentException.class), // 19. Empty string – invalid format
        Arguments.of("Empty string", "", converter, IllegalArgumentException.class), // 20. Whitespace‑only string – invalid format
        Arguments.of("Whitespace‑only string", "   ", converter, IllegalArgumentException.class));
    }

    @Test
    void toPeriod_FromMapWithPeriodKey() {
        // GIVEN
        Map<String, Object> source = new HashMap<>();
        // ISO‑8601 period string
        source.put(MapConversions.PERIOD, "P2Y3M5D");
        // WHEN
        Period result = MapConversions.toPeriod(source, converter);
        // THEN
        assertNotNull(result);
        assertEquals(Period.of(2, 3, 5), result);
    }

    @Test
    void toPeriod_FromMapWithValueKey() {
        // GIVEN
        Map<String, Object> source = new HashMap<>();
        // Only years
        source.put(MapConversions.VALUE, "P1Y");
        // WHEN
        Period result = MapConversions.toPeriod(source, converter);
        // THEN
        assertNotNull(result);
        assertEquals(Period.ofYears(1), result);
    }

    @Test
    void toPeriod_FromMapWithVKey() {
        // GIVEN
        Map<String, Object> source = new HashMap<>();
        // Ten days
        source.put(MapConversions.V, "P10D");
        // WHEN
        Period result = MapConversions.toPeriod(source, converter);
        // THEN
        assertNotNull(result);
        assertEquals(Period.ofDays(10), result);
    }

    @Test
    void toPeriod_FromPeriodInstanceReturnsSame() {
        // GIVEN
        Period original = Period.ofMonths(4);
        // WHEN
        Period result = MapConversions.toPeriod(original, converter);
        // THEN
        // The conversion should return the same instance (or an equal one)
        assertNotNull(result);
        assertEquals(original, result);
    }

    @Test
    void toPeriod_NullInputReturnsNull() {
        // GIVEN
        Object source = null;
        // WHEN
        Period result = MapConversions.toPeriod(source, converter);
        // THEN
        assertNull(result);
    }

    /**
     * Parameterized test that covers the exhaustive list of scenarios described in the JSON test‑case
     * specification.  Each argument consists of:
     * <ul>
     *   <li>a human‑readable description (used only for debugging)</li>
     *   <li>the {@code from} object supplied to {@code MapConversions.toPeriod}</li>
     *   <li>the {@code Converter} instance (or {@code null} for the null‑converter case)</li>
     *   <li>the expected outcome – either a {@link Period}, {@code null}, or an exception class</li>
     * </ul>
     */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("provideToPeriodCases")
    void toPeriod_VariousScenarios(String description, Object from, Converter conv, Object expected) {
        if (expected instanceof Class && Throwable.class.isAssignableFrom((Class<?>) expected)) {
            // Expected an exception
            assertThrows((Class<? extends Throwable>) expected, () -> MapConversions.toPeriod(from, conv), description);
        } else {
            // Expected a normal result (Period or null)
            Period result = MapConversions.toPeriod(from, conv);
            if (expected == null) {
                assertNull(result, description);
            } else {
                assertNotNull(result, description);
                assertEquals(expected, result, description);
            }
        }
    }
}