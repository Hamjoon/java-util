package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import static com.cedarsoftware.util.convert.MapConversions.DATE;
import static com.cedarsoftware.util.convert.MapConversions.TIME;
import static com.cedarsoftware.util.convert.MapConversions.ZONE;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.verifyNoInteractions;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ZonedDateTimeConversions_toMap_Test {

    /**
     * Shared Converter instance – the method under test does not use it, but a real instance is convenient.
     */
    private static Converter converter;

    /**
     * A sample ZonedDateTime used in several tests.
     */
    private static ZonedDateTime sampleZdt;

    @BeforeAll
    static void setupBeforeAll() {
        // Create a default Converter (no special options required for this test)
        // Converter requires a ConverterOptions instance.
//         converter = new Converter(new ConverterOptions());
        // Example ZonedDateTime with a known zone and precise fields
        // year, month, day, hour, minute, second, nanosecond, zone
        sampleZdt = ZonedDateTime.of(// year
        2023, // month
        5, // day
        10, // hour
        15, // minute
        30, // second
        45, // nanosecond
        123_000_000, ZoneId.of("America/New_York"));
    }

    @AfterAll
    static void teardownAfterAll() {
        // Explicitly release references (helps GC in large test suites)
        converter = null;
        sampleZdt = null;
    }

    private static Stream<Arguments> provideNormalConversionCases() {
        return Stream.of(Arguments.of("Standard ZonedDateTime with a named zone", ZonedDateTime.parse("2023-03-25T10:15:30+01:00[Europe/Paris]"), Map.of(DATE, "2023-03-25", TIME, "10:15:30", ZONE, "Europe/Paris")), Arguments.of("Leap‑day at midnight in UTC (seconds omitted)", ZonedDateTime.parse("2020-02-29T00:00:00Z[UTC]"), Map.of(DATE, "2020-02-29", TIME, "00:00", ZONE, "UTC")), Arguments.of("Maximum nanosecond precision with a negative offset zone", ZonedDateTime.parse("2021-12-31T23:59:59.999999999-05:00[America/New_York]"), Map.of(DATE, "2021-12-31", TIME, "23:59:59.999999999", ZONE, "America/New_York")));
    }

    private static Stream<Arguments> provideOffsetOnlyCases() {
        return Stream.of(Arguments.of("Pure offset +02:00 without region ID", ZonedDateTime.parse("2022-01-01T12:34:56+02:00"), Map.of(DATE, "2022-01-01", TIME, "12:34:56", ZONE, "+02:00")), Arguments.of("Zero offset +00:00 with nanosecond precision", ZonedDateTime.parse("2022-06-15T08:30:45.123456789+00:00"), Map.of(DATE, "2022-06-15", TIME, "08:30:45.123456789", ZONE, "+00:00")));
    }

    private static Stream<Arguments> provideMidnightWithoutSecondsCases() {
        return Stream.of(Arguments.of("Midnight time where seconds are zero – seconds omitted", ZonedDateTime.parse("2021-04-05T00:00:00-03:00[America/Sao_Paulo]"), Map.of(DATE, "2021-04-05", TIME, "00:00", ZONE, "America/Sao_Paulo")));
    }

    @Test
    void toMapProducesCorrectEntries() {
        // Act
        Map<String, Object> result = ZonedDateTimeConversions.toMap(sampleZdt, converter);
        // Assert
        assertNotNull(result, "Resulting map should not be null");
        assertEquals(3, result.size(), "Map should contain exactly three entries");
        assertEquals(sampleZdt.toLocalDate().toString(), result.get(DATE), "DATE entry should match the ZonedDateTime's local date string");
        assertEquals(sampleZdt.toLocalTime().toString(), result.get(TIME), "TIME entry should match the ZonedDateTime's local time string");
        assertEquals(sampleZdt.getZone().toString(), result.get(ZONE), "ZONE entry should match the ZonedDateTime's zone ID string");
    }

    @Test
    void toMapIgnoresConverterArgument(@Mock Converter mockConverter) {
        // Act
        Map<String, Object> result = ZonedDateTimeConversions.toMap(sampleZdt, mockConverter);
        // Assert – the map content must still be correct
        assertEquals(sampleZdt.toLocalDate().toString(), result.get(DATE));
        assertEquals(sampleZdt.toLocalTime().toString(), result.get(TIME));
        assertEquals(sampleZdt.getZone().toString(), result.get(ZONE));
        // Verify that the method never interacted with the provided Converter
        verifyNoInteractions(mockConverter);
    }

    @Test
    void toMapThrowsNullPointerExceptionWhenSourceIsNull() {
        // Act & Assert
        assertThrows(NullPointerException.class, () -> ZonedDateTimeConversions.toMap(null, converter), "Passing a null source should result in NullPointerException");
    }

    /**
     * Normal conversion cases (named zones, leap day, nanosecond precision).
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("provideNormalConversionCases")
    void toMapNormalConversion(String description, ZonedDateTime input, Map<String, String> expected) {
        Map<String, Object> result = ZonedDateTimeConversions.toMap(input, converter);
        assertEquals(3, result.size(), "Map must contain exactly three entries");
        assertEquals(expected.get(DATE), result.get(DATE), "DATE entry mismatch");
        assertEquals(expected.get(TIME), result.get(TIME), "TIME entry mismatch");
        assertEquals(expected.get(ZONE), result.get(ZONE), "ZONE entry mismatch");
    }

    /**
     * Offset‑only zone cases (pure offset without region ID).
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("provideOffsetOnlyCases")
    void toMapOffsetOnlyZone(String description, ZonedDateTime input, Map<String, String> expected) {
        Map<String, Object> result = ZonedDateTimeConversions.toMap(input, converter);
        assertEquals(expected, Map.of(DATE, result.get(DATE), TIME, result.get(TIME), ZONE, result.get(ZONE)), "Map entries do not match expected values");
    }

    /**
     * Midnight case where seconds are zero – the string representation omits seconds.
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("provideMidnightWithoutSecondsCases")
    void toMapMidnightWithoutSeconds(String description, ZonedDateTime input, Map<String, String> expected) {
        Map<String, Object> result = ZonedDateTimeConversions.toMap(input, converter);
        assertEquals(expected.get(DATE), result.get(DATE));
        assertEquals(expected.get(TIME), result.get(TIME));
        assertEquals(expected.get(ZONE), result.get(ZONE));
    }

    /**
     * Invalid source type – expecting a ClassCastException.
     */
    @Test
    void toMapInvalidSourceTypeThrowsClassCastException() {
        // plain String
        Object notAZonedDateTime = "2022-01-01";
        assertThrows(ClassCastException.class, () -> ZonedDateTimeConversions.toMap(notAZonedDateTime, converter), "Passing a non‑ZonedDateTime should result in ClassCastException");
    }

    /**
     * Verify that a non‑null converter is ignored (same as earlier test but using a mock).
     */
    @Test
    void toMapWithNonNullConverterIsIgnored(@Mock Converter dummy) {
        Map<String, Object> result = ZonedDateTimeConversions.toMap(sampleZdt, dummy);
        assertEquals(sampleZdt.toLocalDate().toString(), result.get(DATE));
        assertEquals(sampleZdt.toLocalTime().toString(), result.get(TIME));
        assertEquals(sampleZdt.getZone().toString(), result.get(ZONE));
        verifyNoInteractions(dummy);
    }

    /**
     * Insertion‑order preservation test – the map must iterate keys in DATE, TIME, ZONE order.
     */
    @Test
    void toMapPreservesInsertionOrder() {
        ZonedDateTime zdt = ZonedDateTime.parse("2024-02-29T14:20:15+05:30[Asia/Kolkata]");
        Map<String, Object> result = ZonedDateTimeConversions.toMap(zdt, converter);
        // Expected order
        List<String> expectedOrder = List.of(DATE, TIME, ZONE);
        List<String> actualOrder = new ArrayList<>(result.keySet());
        assertEquals(expectedOrder, actualOrder, "Map key iteration order should be DATE, TIME, ZONE");
        // Also verify contents
        assertEquals("2024-02-29", result.get(DATE));
        assertEquals("14:20:15", result.get(TIME));
        assertEquals("Asia/Kolkata", result.get(ZONE));
    }
}