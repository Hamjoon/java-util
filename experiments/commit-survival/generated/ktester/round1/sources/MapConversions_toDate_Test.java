package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.sql.Timestamp;
import java.time.*;
import java.util.*;

@ExtendWith(MockitoExtension.class)
class MapConversions_toDate_Test {

    /**
     * Converter used for all test cases.
     */
    private static Converter converter;

    @BeforeAll
    static void setupBeforeAll() {
        // The Converter now requires a ConverterOptions instance.
        // Using the default options provides the same behaviour as the no‑arg constructor used previously.
//         converter = new Converter(new ConverterOptions());
    }

    @AfterAll
    static void teardownAfterAll() {
        // Release the static converter reference.
        converter = null;
    }

    /**
     * Verify that a {@link java.util.Date} passed directly to {@code toDate}
     * is returned (or an equivalent Date) without alteration.
     */
    @Test
    void toDate_givenDate_returnsSameInstant() {
        // GIVEN
        Date now = new Date();
        // WHEN
        Date result = MapConversions.toDate(now, converter);
        // THEN
        assertNotNull(result, "Resulting Date should not be null");
        // The conversion creates a new Date instance, but the instant (epoch millis) must be identical.
        assertEquals(now.getTime(), result.getTime(), "The epoch milliseconds of the returned Date must match the original");
    }

    /**
     * Verify that a {@link java.util.Map} containing the {@code epochMillis} key
     * is converted to a {@link Date} with the corresponding instant.
     */
    @Test
    void toDate_givenMapWithEpochMillis_returnsCorrectDate() {
        // GIVEN
        // 2020‑12‑01T00:00:00Z
        long expectedMillis = 1_609_459_200_000L;
        Map<String, Object> map = new HashMap<>();
        map.put("epochMillis", expectedMillis);
        // WHEN
        Date result = MapConversions.toDate(map, converter);
        // THEN
        assertNotNull(result, "Resulting Date should not be null");
        assertEquals(expectedMillis, result.getTime(), "Date should represent the epochMillis supplied in the map");
    }

    /**
     * Verify that a {@link java.util.Map} without {@code epochMillis} but with a
     * {@code date} entry (as a String) is still converted to a {@link Date}.
     * This exercises the fallback path that ultimately calls {@code fromMap}.
     */
    @Test
    void toDate_givenMapWithDateString_fallbackConversion() {
        // GIVEN
        // ISO‑8601 date string – the converter is able to parse this format.
        String isoDate = "2023-01-15";
        Map<String, Object> map = new HashMap<>();
        map.put("date", isoDate);
        // WHEN
        Date result = MapConversions.toDate(map, converter);
        // THEN
        assertNotNull(result, "Resulting Date should not be null");
        // The exact epoch value depends on the default time‑zone used by the converter.
        // We only assert that the conversion succeeded and produced a Date after the epoch.
        assertTrue(result.getTime() > 0, "Converted Date should represent a time after the epoch");
    }

    /**
     * Fallback path: map contains a {@code date} key whose value is a {@link Date}.
     * {@code toEpochMillis} cannot derive an epoch, so {@code fromMap} should
     * return the same instant.
     */
    @Test
    void toDate_givenMapWithDateValue_fallbackReturnsSameInstant() {
        // 2021‑06‑01T00:00:00Z
        Date expected = new Date(1_622_505_600_000L);
        Map<String, Object> map = Collections.singletonMap("date", expected);
        Date result = MapConversions.toDate(map, converter);
        assertNotNull(result);
        assertEquals(expected.getTime(), result.getTime(), "The Date returned from the fallback should match the Date stored under 'date'");
    }

    /**
     * Epoch‑millis path (no nanos) – a plain {@link Long} representing epoch millis.
     */
    @Test
    void toDate_givenLongEpochMillis_returnsExactDate() {
        // 2021‑06‑01T00:00:00Z
        long epoch = 1_622_505_600_000L;
        Date result = MapConversions.toDate(epoch, converter);
        assertNotNull(result);
        assertEquals(epoch, result.getTime(), "Date created from a Long epochMillis must match the supplied value");
    }

    /**
     * Epoch‑millis path with nanos – an {@link Instant} that carries nanosecond
     * precision. The resulting {@link Date} should include the millisecond part.
     */
    @Test
    void toDate_givenInstantWithNanos_returnsDateWithMillis() {
        // +0.5s
        Instant instant = Instant.ofEpochSecond(1_622_505_600L, 500_000_000L);
        Date result = MapConversions.toDate(instant, converter);
        assertNotNull(result);
        assertEquals(1_622_505_600_500L, result.getTime(), "Date should include the nanosecond fraction converted to milliseconds");
    }

    /**
     * {@link Timestamp} that contains both epoch‑millis and nanos.
     */
    @Test
    void toDate_givenTimestampWithNanos_returnsDateWithMillis() {
        Instant instant = Instant.ofEpochSecond(1_622_505_600L, 750_000_000L);
        Timestamp ts = Timestamp.from(instant);
        Date result = MapConversions.toDate(ts, converter);
        assertNotNull(result);
        assertEquals(1_622_505_600_750L, result.getTime(), "Timestamp nanos should be reflected in the resulting Date");
    }

    /**
     * {@link Calendar} instance set to a known epoch instant (UTC).
     */
    @Test
    void toDate_givenCalendar_returnsMatchingDate() {
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.setTimeInMillis(1_622_505_600_000L);
        Date result = MapConversions.toDate(cal, converter);
        assertNotNull(result);
        assertEquals(1_622_505_600_000L, result.getTime(), "Date derived from Calendar must match its millis");
    }

    /**
     * Map containing only {@code epochMillis} key (no nanos).
     */
    @Test
    void toDate_givenMapWithOnlyEpochMillis_returnsDate() {
        Map<String, Object> map = Collections.singletonMap("epochMillis", 1_622_505_600_000L);
        Date result = MapConversions.toDate(map, converter);
        assertNotNull(result);
        assertEquals(1_622_505_600_000L, result.getTime(), "Map with epochMillis only should produce the correct Date");
    }

    /**
     * Map containing {@code epochMillis} and {@code nanos} keys.
     */
    @Test
    void toDate_givenMapWithEpochMillisAndNanos_returnsDateWithMillis() {
        Map<String, Object> map = Map.of("epochMillis", 1_622_505_600_000L, "nanos", 500_000_000);
        Date result = MapConversions.toDate(map, converter);
        assertNotNull(result);
        assertEquals(1_622_505_600_500L, result.getTime(), "Nanos should be added (as milliseconds) to the epoch millis");
    }

    /**
     * Fallback path – map contains only a {@code time} entry.
     * Expected epoch: 12:34:56 on 1970‑01‑01 UTC.
     */
    @Test
    void toDate_givenMapWithOnlyTime_fallbackCreatesDateAtEpochDay() {
        Map<String, Object> map = Collections.singletonMap("time", LocalTime.of(12, 34, 56));
        Date result = MapConversions.toDate(map, converter);
        assertNotNull(result);
        assertEquals(45_296_000L, result.getTime(), "Time‑only map should be interpreted as that time on the epoch date");
    }

    /**
     * Fallback path – map contains {@code date}, {@code time} and {@code zone}.
     */
    @Test
    void toDate_givenMapWithDateTimeAndZone_fallbackCreatesZonedDateTime() {
        Map<String, Object> map = Map.of("date", LocalDate.of(2021, 6, 1), "time", LocalTime.of(12, 0, 0), "zone", "UTC");
        Date result = MapConversions.toDate(map, converter);
        assertNotNull(result);
        assertEquals(1_622_548_800_000L, result.getTime(), "Combined date, time and zone should yield the correct instant");
    }

    /**
     * Null input should result in {@code null} without throwing.
     */
    @Test
    void toDate_givenNullInput_returnsNull() {
        Date result = MapConversions.toDate(null, converter);
        assertNull(result, "Null source should produce null output");
    }

    /**
     * Passing a {@code null} converter must raise {@link NullPointerException}
     * because {@code toEpochMillis} dereferences it.
     */
    @Test
    void toDate_givenNullConverter_throwsNPE() {
        assertThrows(NullPointerException.class, () -> MapConversions.toDate(1_622_505_600_000L, null), "A null Converter should cause NPE");
    }

    /**
     * Unsupported source type (Boolean) should result in {@link IllegalArgumentException}.
     */
    @Test
    void toDate_givenBoolean_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> MapConversions.toDate(Boolean.TRUE, converter), "Boolean cannot be converted to Date");
    }

    /**
     * Map with non‑numeric {@code epochMillis} value should cause {@link IllegalArgumentException}.
     */
    @Test
    void toDate_givenMapWithNonNumericEpochMillis_throwsIllegalArgumentException() {
        Map<String, Object> map = Collections.singletonMap("epochMillis", "notANumber");
        assertThrows(IllegalArgumentException.class, () -> MapConversions.toDate(map, converter), "Non‑numeric epochMillis must trigger IllegalArgumentException");
    }

    /**
     * Map with non‑numeric {@code nanos} value should cause {@link IllegalArgumentException}.
     */
    @Test
    void toDate_givenMapWithNonNumericNanos_throwsIllegalArgumentException() {
        Map<String, Object> map = Map.of("epochMillis", 1_622_505_600_000L, "nanos", "500M");
        assertThrows(IllegalArgumentException.class, () -> MapConversions.toDate(map, converter), "Non‑numeric nanos must trigger IllegalArgumentException");
    }

    /**
     * Map with an invalid zone identifier should cause {@link DateTimeException}.
     */
    @Test
    void toDate_givenMapWithInvalidZone_throwsDateTimeException() {
        Map<String, Object> map = Map.of("date", LocalDate.of(2021, 6, 1), "time", LocalTime.NOON, "zone", "invalid/zone");
        assertThrows(DateTimeException.class, () -> MapConversions.toDate(map, converter), "Invalid zone ID must trigger DateTimeException");
    }

    /**
     * Map with a {@code date} entry of the wrong type (Integer) should cause {@link IllegalArgumentException}.
     */
    @Test
    void toDate_givenMapWithDateWrongType_throwsIllegalArgumentException() {
        Map<String, Object> map = Map.of("date", 12345, "time", LocalTime.of(12, 0));
        assertThrows(IllegalArgumentException.class, () -> MapConversions.toDate(map, converter), "Wrong type for 'date' entry must trigger IllegalArgumentException");
    }

    /**
     * Map with a {@code time} entry of the wrong type (String) should cause {@link IllegalArgumentException}.
     */
    @Test
    void toDate_givenMapWithTimeWrongType_throwsIllegalArgumentException() {
        Map<String, Object> map = Map.of("date", LocalDate.of(2021, 6, 1), "time", "12:00");
        assertThrows(IllegalArgumentException.class, () -> MapConversions.toDate(map, converter), "Wrong type for 'time' entry must trigger IllegalArgumentException");
    }

    /**
     * Map with {@code epochMillis}=null should cause {@link NullPointerException}
     * when the implementation attempts to unbox the value.
     */
    @Test
    void toDate_givenMapWithNullEpochMillis_throwsNullPointerException() {
        Map<String, Object> map = Collections.singletonMap("epochMillis", null);
        assertThrows(NullPointerException.class, () -> MapConversions.toDate(map, converter), "Null epochMillis value must trigger NullPointerException");
    }
}