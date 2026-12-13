package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.sql.Date;
import java.util.Map;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.*;
import java.time.format.DateTimeParseException;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class MapConversions_toSqlDate_Test {

    private Converter converter;

    @BeforeEach
    void setupBeforeEach() {
        // The Converter requires a ConverterOptions instance.  Using the default
        // constructor of ConverterOptions gives us a fully functional Converter
        // with the standard configuration.
//         converter = new Converter(new ConverterOptions());
    }

    /**
     * When the source object is a {@link java.util.Date}, {@code toEpochMillis}
     * can compute the epoch value, so the method should return a {@code java.sql.Date}
     * representing the same instant.
     */
    @Test
    void toSqlDate_givenJavaUtilDate_returnsSqlDateWithSameInstant() {
        // GIVEN
        // 2022‑01‑01 00:00:00 UTC
        java.util.Date source = new java.util.Date(1_640_995_200_000L);
        // WHEN
        java.sql.Date result = MapConversions.toSqlDate(source, converter);
        // THEN
        assertNotNull(result, "Resulting Date must not be null");
        assertEquals(source.getTime(), result.getTime(), "The sql Date should represent the same epoch milliseconds as the source Date");
    }

    /**
     * When the source is a {@link Map} that contains the {@code "epochMillis"} key,
     * {@code toEpochMillis} returns a non‑null entry and the method builds the date
     * directly from that value.
     */
    @Test
    void toSqlDate_givenMapWithEpochMillis_returnsCorrespondingSqlDate() {
        // GIVEN
        // 2020‑12‑01 00:00:00 UTC
        long epochMillis = 1_609_459_200_000L;
        Map<String, Object> source = Map.of(MapConversions.EPOCH_MILLIS, epochMillis);
        // WHEN
        java.sql.Date result = MapConversions.toSqlDate(source, converter);
        // THEN
        assertNotNull(result, "Resulting Date must not be null");
        assertEquals(epochMillis, result.getTime(), "The sql Date should be built from the epochMillis value supplied in the map");
    }

    /**
     * When the source map does **not** contain an {@code "epochMillis"} entry,
     * {@code toEpochMillis} returns {@code null} and the method delegates to {@code fromMap}.
     * The {@code fromMap} implementation extracts a date from the {@code "date"} key.
     * This test supplies such a map and verifies the conversion result.
     */
    @Test
    void toSqlDate_givenMapWithoutEpochMillis_usesFromMapFallback() {
        // GIVEN
        // 2021‑05‑05 01:46:40 UTC
        java.util.Date expected = new java.util.Date(1_620_000_000_000L);
        Map<String, Object> source = Map.of(MapConversions.DATE, expected);
        // WHEN
        java.sql.Date result = MapConversions.toSqlDate(source, converter);
        // THEN
        assertNotNull(result, "Resulting Date must not be null");
        assertEquals(expected.getTime(), result.getTime(), "The sql Date should be created from the 'date' entry when epochMillis is absent");
    }

    @Test
    void toSqlDate_givenInstant_withNanoseconds_combinesEpochAndNanos() {
        // GIVEN: an Instant with 1 second and 500 ms (500 000 000 ns)
        Instant source = Instant.ofEpochSecond(1, 500_000_000L);
        // WHEN
        Date result = MapConversions.toSqlDate(source, converter);
        // THEN
        assertNotNull(result);
        assertEquals(1_500L, result.getTime(), "The sql Date should combine epoch‑millis (1000) and nanos (500 000 000 → 500 ms)");
    }

    @Test
    void toSqlDate_givenMapWithTimeAndZone_usesUtcWhenZoneIsUtc() {
        // GIVEN
        Map<String, Object> source = Map.of(MapConversions.TIME, "03:04:05", MapConversions.ZONE, "UTC");
        // Expected epoch: 3h 4m 5s = 11 045 000 ms
        long expected = ((3 * 3600) + (4 * 60) + 5) * 1_000L;
        // WHEN
        java.sql.Date result = MapConversions.toSqlDate(source, converter);
        // THEN
        assertNotNull(result);
        assertEquals(expected, result.getTime(), "The sql Date should represent the time on 1970‑01‑01 in UTC");
    }

    @Test
    void toSqlDate_givenMapWithDateTimeAndZoneOffset_combinesCorrectly() {
        // GIVEN
        Map<String, Object> source = Map.of(MapConversions.DATE, "2022-08-15", MapConversions.TIME, "10:20:30", MapConversions.ZONE, "+02:00");
        // Build the expected instant: 2022‑08‑15T10:20:30+02:00 → UTC 08:20:30
        LocalDate date = LocalDate.parse("2022-08-15");
        LocalTime time = LocalTime.parse("10:20:30");
        ZoneOffset offset = ZoneOffset.of("+02:00");
        long expected = ZonedDateTime.of(date, time, offset).toInstant().toEpochMilli();
        // WHEN
        java.sql.Date result = MapConversions.toSqlDate(source, converter);
        // THEN
        assertNotNull(result);
        assertEquals(expected, result.getTime(), "The sql Date should reflect the UTC instant after applying the zone offset");
    }

    @Test
    void toSqlDate_givenNullSource_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> MapConversions.toSqlDate(null, converter), "Passing a null source should result in NPE");
    }

    @Test
    void toSqlDate_givenNullConverter_throwsNullPointerException() {
        Instant source = Instant.ofEpochSecond(0);
        assertThrows(NullPointerException.class, () -> MapConversions.toSqlDate(source, null), "Passing a null Converter should result in NPE");
    }

    @Test
    void toSqlDate_givenMapWithoutRecognisedKeys_throwsIllegalArgumentException() {
        Map<String, Object> source = Map.of("foo", "bar");
        assertThrows(IllegalArgumentException.class, () -> MapConversions.toSqlDate(source, converter), "Map without any known keys should cause IllegalArgumentException");
    }

    @Test
    void toSqlDate_givenMapWithNonNumericEpochMillis_throwsIllegalArgumentException() {
        Map<String, Object> source = Map.of(MapConversions.EPOCH_MILLIS, "notANumber");
        assertThrows(IllegalArgumentException.class, () -> MapConversions.toSqlDate(source, converter), "Non‑numeric epochMillis value should cause IllegalArgumentException");
    }

    @Test
    void toSqlDate_givenMapWithInvalidTimeFormat_throwsDateTimeParseException() {
        Map<String, Object> source = Map.of(MapConversions.TIME, "25:61:61");
        assertThrows(DateTimeParseException.class, () -> MapConversions.toSqlDate(source, converter), "Invalid time format should result in DateTimeParseException");
    }

    @Test
    void toSqlDate_givenMapWithInvalidDateFormat_throwsDateTimeParseException() {
        Map<String, Object> source = Map.of(MapConversions.DATE, "2022-13-40");
        assertThrows(DateTimeParseException.class, () -> MapConversions.toSqlDate(source, converter), "Invalid date format should result in DateTimeParseException");
    }

    @Test
    void toSqlDate_givenMapWithInvalidZoneFormat_throwsDateTimeException() {
        Map<String, Object> source = Map.of(MapConversions.DATE, "2022-08-15", MapConversions.TIME, "10:20:30", MapConversions.ZONE, "NotAZone");
        assertThrows(DateTimeException.class, () -> MapConversions.toSqlDate(source, converter), "Unresolvable zone identifier should cause DateTimeException");
    }

    @Test
    void toSqlDate_givenMapWithDateOnly_throwsIllegalArgumentException() {
        Map<String, Object> source = Map.of(MapConversions.DATE, "2022-08-15");
        assertThrows(IllegalArgumentException.class, () -> MapConversions.toSqlDate(source, converter), "Map containing only a date without time should cause IllegalArgumentException");
    }
}