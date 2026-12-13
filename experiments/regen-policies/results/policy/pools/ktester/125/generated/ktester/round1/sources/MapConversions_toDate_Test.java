package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.sql.Timestamp;
import java.time.*;
import java.util.*;
import java.util.stream.Stream;

class MapConversions_toDate_Test {

    private Converter converter;

    @BeforeEach
    void setupBeforeEach() {
        // The Converter requires a ConverterOptions instance.  Using the default
        // options is sufficient for these tests.
//         converter = new Converter(new ConverterOptions());
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup required
        converter = null;
    }

    private static Stream<Arguments> provideValidInputs() {
        // Instant with nanos
        Instant instantWithNanos = Instant.ofEpochSecond(1_609_459_200L, 500_000_000L);
        // 1609459200500
        long instantWithNanosEpoch = 1_609_459_200_500L;
        // Instant without nanos
        Instant instantZeroNanos = Instant.ofEpochSecond(1_622_505_600L);
        // 1622505600000
        long instantZeroNanosEpoch = 1_622_505_600_000L;
        // Direct java.util.Date
        Date directDate = new Date(0L);
        long directDateEpoch = 0L;
        // Long epochMillis
        Long longEpoch = Long.valueOf(1_622_505_600_000L);
        long longEpochExpected = 1_622_505_600_000L;
        // String ISO‑8601 instant
        String isoString = "2021-06-01T12:34:56Z";
        // 1622550896000
        long isoStringEpoch = 1_622_550_896_000L;
        // Map with date only (no time)
        Map<String, Object> mapDateOnly = Collections.singletonMap("date", LocalDate.of(2021, 6, 1));
        // 2021-06-01T00:00:00Z
        long mapDateOnlyEpoch = 1_622_505_600_000L;
        // Map with date, time and explicit zone
        Map<String, Object> mapDateTimeZone = Map.of("date", LocalDate.of(2021, 6, 1), "time", LocalTime.of(12, 34, 56), "zone", "America/New_York");
        // 2021-06-01 12:34:56 in New York (UTC‑4) => 2021-06-01T16:34:56Z
        // 1622565296000
        long mapDateTimeZoneEpoch = 1_622_565_296_000L;
        // Map with epochMillis as String
        Map<String, Object> mapEpochString = Collections.singletonMap("epochMillis", "1622505600000");
        long mapEpochStringEpoch = 1_622_505_600_000L;
        // Negative epochMillis (pre‑1970)
        Long negativeEpoch = Long.valueOf(-86_400_000L);
        long negativeEpochExpected = -86_400_000L;
        // java.sql.Timestamp input
        Timestamp timestamp = new Timestamp(1_622_505_600_000L);
        long timestampEpoch = 1_622_505_600_000L;
        // java.util.Calendar input (UTC)
        Calendar calendar = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        calendar.setTimeInMillis(1_622_550_896_000L);
        long calendarEpoch = 1_622_550_896_000L;
        return Stream.of(Arguments.of(instantWithNanos, instantWithNanosEpoch, "Instant with nanoseconds (1609459200500)"), Arguments.of(instantZeroNanos, instantZeroNanosEpoch, "Instant without nanoseconds (1622505600000)"), Arguments.of(directDate, directDateEpoch, "Direct java.util.Date (epoch 0)"), Arguments.of(longEpoch, longEpochExpected, "Long epochMillis input (1622505600000)"), Arguments.of(isoString, isoStringEpoch, "String ISO‑8601 instant (1622550896000)"), Arguments.of(mapDateOnly, mapDateOnlyEpoch, "Map with date only (1622505600000)"), Arguments.of(mapDateTimeZone, mapDateTimeZoneEpoch, "Map with date, time and explicit zone (1622565296000)"), Arguments.of(mapEpochString, mapEpochStringEpoch, "Map with epochMillis as String (1622505600000)"), Arguments.of(negativeEpoch, negativeEpochExpected, "Negative epochMillis (pre‑1970) (-86400000)"), Arguments.of(timestamp, timestampEpoch, "java.sql.Timestamp input (1622505600000)"), Arguments.of(calendar, calendarEpoch, "java.util.Calendar input (1622550896000)"));
    }

    /**
     * Verify that a map containing only the {@code epochMillis} key is converted to a {@link Date}
     * with the same millisecond value.
     */
    @Test
    void toDate_fromMapWithEpochMillis_only() {
        // 2021‑01‑01T00:00:00Z
        long epoch = 1_609_459_200_000L;
        Map<String, Object> source = new HashMap<>();
        source.put("epochMillis", epoch);
        Date result = MapConversions.toDate(source, converter);
        assertNotNull(result, "Resulting Date should not be null");
        assertEquals(epoch, result.getTime(), "Date should represent the exact epochMillis value");
    }

    /**
     * Verify that a map containing {@code epochMillis} and {@code nanos} is converted to a {@link Date}
     * where the nanoseconds are added (converted to milliseconds).
     */
    @Test
    void toDate_fromMapWithEpochMillisAndNanos() {
        // base milliseconds
        long epoch = 1_609_459_200_000L;
        // 0.5 seconds → 500 ms
        int nanos = 500_000_000;
        Map<String, Object> source = new HashMap<>();
        source.put("epochMillis", epoch);
        source.put("nanos", nanos);
        Date result = MapConversions.toDate(source, converter);
        assertNotNull(result, "Resulting Date should not be null");
        long expected = epoch + (nanos / 1_000_000L);
        assertEquals(expected, result.getTime(), "Date should include the nanoseconds converted to milliseconds");
    }

    /**
     * When the source map does not contain {@code epochMillis}, {@code toDate} should fall back
     * to the generic {@code fromMap} logic. Supplying a map with a {@code date} entry should
     * result in that exact {@link Date} instance (or an equivalent one) being returned.
     */
    @Test
    void toDate_fallbackToFromMap_usingDateKey() {
        Date expected = new Date(1_600_000_000_000L);
        Map<String, Object> source = new HashMap<>();
        source.put("date", expected);
        Date result = MapConversions.toDate(source, converter);
        assertNotNull(result, "Resulting Date should not be null");
        assertEquals(expected.getTime(), result.getTime(), "Fallback conversion should return the Date supplied under the 'date' key");
    }

    /* -------------------------------------------------------------------------
     *  Parameterized tests for the many successful conversion scenarios
     * ------------------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("provideValidInputs")
    void toDate_successfulConversions(Object from, long expectedEpochMillis, String description) {
        Date result = MapConversions.toDate(from, converter);
        assertNotNull(result, "Result should not be null for: " + description);
        assertEquals(expectedEpochMillis, result.getTime(), "Incorrect epoch millis for: " + description);
    }

    /* -------------------------------------------------------------------------
     *  Tests that expect exceptions
     * ------------------------------------------------------------------------- */
    @Test
    void toDate_nullSource_throwsNPE() {
        assertThrows(NullPointerException.class, () -> MapConversions.toDate(null, converter), "Passing null as source should throw NullPointerException");
    }

    @Test
    void toDate_nullConverter_throwsNPE() {
        Map<String, Object> source = Collections.singletonMap("epochMillis", 1_622_505_600_000L);
        assertThrows(NullPointerException.class, () -> MapConversions.toDate(source, null), "Passing null as converter should throw NullPointerException");
    }

    @Test
    void toDate_invalidMap_throwsIllegalArgumentException() {
        Map<String, Object> source = Collections.singletonMap("foo", "bar");
        assertThrows(IllegalArgumentException.class, () -> MapConversions.toDate(source, converter), "Map with unrecognised keys should throw IllegalArgumentException");
    }
}