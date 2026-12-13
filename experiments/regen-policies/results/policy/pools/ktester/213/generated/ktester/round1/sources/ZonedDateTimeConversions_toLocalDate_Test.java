package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.*;
import java.util.Calendar;
import java.util.Date;
import java.util.Map;
import static com.cedarsoftware.util.convert.MapConversions.ZONED_DATE_TIME;
import java.time.format.DateTimeParseException;
import java.sql.Timestamp;

@ExtendWith(MockitoExtension.class)
class ZonedDateTimeConversions_toLocalDate_Test {

    /**
     * The {@link Converter} used for all test cases.
     */
    private static Converter converter;

    @BeforeAll
    static void setupBeforeAll() {
        // Use the constructor that supplies default options.
//         converter = new Converter(new ConverterOptions());
    }

    @AfterAll
    static void teardownAfterAll() {
        // Release the static converter reference.
        converter = null;
    }

    /**
     * Verify that a {@link ZonedDateTime} is correctly converted to its {@link LocalDate}
     * component, regardless of the zone offset.
     */
    @Test
    void toLocalDate_fromZonedDateTime_returnsCorrectLocalDate() {
        // GIVEN
        ZonedDateTime zdt = ZonedDateTime.of(2023, 5, 10, 15, 30, 0, 0, ZoneId.of("UTC"));
        LocalDate expected = LocalDate.of(2023, 5, 10);
        // WHEN
        LocalDate actual = ZonedDateTimeConversions.toLocalDate(zdt, converter);
        // THEN
        assertEquals(expected, actual, "The LocalDate extracted from the ZonedDateTime should match the expected date");
    }

    /**
     * Verify that a {@link ZonedDateTime} with a non‑UTC zone is still converted to the
     * correct calendar date (the conversion keeps the instant, not the zone‑specific
     * fields).
     */
    @Test
    void toLocalDate_fromZonedDateTimeWithDifferentZone_returnsCorrectLocalDate() {
        // GIVEN
        ZonedDateTime zdt = ZonedDateTime.of(2023, 12, 31, 23, 0, 0, 0, ZoneId.of("America/New_York"));
        // The same instant in UTC is 2024‑01‑01T04:00Z, but the method extracts the date
        // from the ZonedDateTime *as‑is*, i.e., the date part in its own zone.
        LocalDate expected = LocalDate.of(2023, 12, 31);
        // WHEN
        LocalDate actual = ZonedDateTimeConversions.toLocalDate(zdt, converter);
        // THEN
        assertEquals(expected, actual, "The LocalDate should reflect the date component of the source ZonedDateTime, not the UTC date");
    }

    /**
     * Verify that a {@link java.util.Map} representation of a ZonedDateTime (the format
     * used by {@link MapConversions}) is correctly interpreted.
     *
     * The map contains the keys expected by the conversion logic:
     *   - "time"   : epoch‑millis
     *   - "zoneId" : zone identifier string
     */
    @Test
    void toLocalDate_fromMapRepresentation_returnsCorrectLocalDate() {
        // GIVEN
        // corresponds to 2023‑04‑12T00:00:00Z
        long epochMilli = 1_680_000_000_000L;
        String zoneId = "UTC";
        var map = Map.of(MapConversions.ZONED_DATE_TIME, Map.of("time", epochMilli, "zoneId", zoneId));
        LocalDate expected = LocalDate.of(2023, 4, 12);
        // WHEN
        LocalDate actual = ZonedDateTimeConversions.toLocalDate(map, converter);
        // THEN
        assertEquals(expected, actual, "The conversion from a map representation of ZonedDateTime should yield the correct LocalDate");
    }

    /**
     * Verify that passing {@code null} as the source returns {@code null}.
     * The implementation delegates to {@code toDifferentZone}, which returns {@code null}
     * for a null source, and calling {@code toLocalDate()} on a null reference would
     * throw NPE. The method therefore guards against this and returns null.
     */
    @Test
    void toLocalDate_fromNull_returnsNull() {
        // GIVEN
        Object source = null;
        // WHEN
        LocalDate actual = ZonedDateTimeConversions.toLocalDate(source, converter);
        // THEN
        assertNull(actual, "Converting a null source should result in a null LocalDate");
    }

    @Test
    void toLocalDate_fromZonedDateTime() {
        // GIVEN
        ZonedDateTime zdt = ZonedDateTime.of(2022, 3, 15, 10, 30, 0, 0, ZoneId.of("UTC"));
        LocalDate expected = LocalDate.of(2022, 3, 15);
        // WHEN
        LocalDate actual = ZonedDateTimeConversions.toLocalDate(zdt, null);
        // THEN
        assertEquals(expected, actual);
    }

    @Test
    void toLocalDate_fromInstant() {
        // GIVEN
        Instant instant = Instant.parse("2022-12-31T23:00:00Z");
        LocalDate expected = LocalDate.of(2022, 12, 31);
        // WHEN
        LocalDate actual = ZonedDateTimeConversions.toLocalDate(instant, null);
        // THEN
        assertEquals(expected, actual);
    }

    @Test
    void toLocalDate_fromDate() {
        // GIVEN
        // java.util.Date uses year offset from 1900
        Date date = new Date(2020 - 1900, Calendar.FEBRUARY, 29, 12, 0, 0);
        LocalDate expected = LocalDate.of(2020, 2, 29);
        // WHEN
        LocalDate actual = ZonedDateTimeConversions.toLocalDate(date, null);
        // THEN
        assertEquals(expected, actual);
    }

    @Test
    void toLocalDate_fromTimestamp() {
        // GIVEN
        Timestamp ts = Timestamp.from(Instant.EPOCH);
        LocalDate expected = LocalDate.of(1970, 1, 1);
        // WHEN
        LocalDate actual = ZonedDateTimeConversions.toLocalDate(ts, null);
        // THEN
        assertEquals(expected, actual);
    }

    @Test
    void toLocalDate_fromStringISO() {
        // GIVEN
        String iso = "2021-07-04T15:20:30+02:00[Europe/Paris]";
        LocalDate expected = LocalDate.of(2021, 7, 4);
        // WHEN
        LocalDate actual = ZonedDateTimeConversions.toLocalDate(iso, null);
        // THEN
        assertEquals(expected, actual);
    }

    @Test
    void toLocalDate_fromLongEpochMilli() {
        // GIVEN
        // epoch instant
        Long epochMilli = 0L;
        LocalDate expected = LocalDate.of(1970, 1, 1);
        // WHEN
        LocalDate actual = ZonedDateTimeConversions.toLocalDate(epochMilli, null);
        // THEN
        assertEquals(expected, actual);
    }

    @Test
    void toLocalDate_fromMapWithZonedDateTimeKey() {
        // GIVEN
        ZonedDateTime zdt = ZonedDateTime.of(1999, 12, 31, 23, 59, 59, 0, ZoneId.of("UTC"));
        Map<String, Object> map = Map.of(ZONED_DATE_TIME, zdt);
        LocalDate expected = LocalDate.of(1999, 12, 31);
        // WHEN
        LocalDate actual = ZonedDateTimeConversions.toLocalDate(map, converter);
        // THEN
        assertEquals(expected, actual);
    }

    @Test
    void toLocalDate_boundaryDSTTransition() {
        // GIVEN
        // The 2:30 AM time on 2021‑03‑14 does not exist in New York (spring forward).
        // ZonedDateTime.of resolves the gap by moving forward to the next valid offset.
        ZonedDateTime zdt = ZonedDateTime.of(LocalDateTime.of(2021, 3, 14, 2, 30), ZoneId.of("America/New_York"));
        LocalDate expected = LocalDate.of(2021, 3, 14);
        // WHEN
        LocalDate actual = ZonedDateTimeConversions.toLocalDate(zdt, null);
        // THEN
        assertEquals(expected, actual);
    }

    @Test
    void toLocalDate_nullInput_throwsNullPointerException() {
        // GIVEN
        Object source = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> ZonedDateTimeConversions.toLocalDate(source, null));
    }

    @Test
    void toLocalDate_unsupportedType_throwsClassCastException() {
        // GIVEN
        Boolean source = Boolean.TRUE;
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> ZonedDateTimeConversions.toLocalDate(source, null));
    }

    @Test
    void toLocalDate_invalidStringFormat_throwsDateTimeParseException() {
        // GIVEN
        String badString = "not-a-date-time";
        // WHEN / THEN
        assertThrows(DateTimeParseException.class, () -> ZonedDateTimeConversions.toLocalDate(badString, null));
    }

    @Test
    void toLocalDate_mapWithoutZonedDateTimeKey_throwsIllegalArgumentException() {
        // GIVEN
        Map<String, Object> map = Map.of("someOtherKey", ZonedDateTime.now());
        // WHEN / THEN
        assertThrows(IllegalArgumentException.class, () -> ZonedDateTimeConversions.toLocalDate(map, converter));
    }

    @Test
    void toLocalDate_unsupportedNumericType_throwsClassCastException() {
        // GIVEN
        Double source = 3.14159;
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> ZonedDateTimeConversions.toLocalDate(source, null));
    }

    @Test
    void toLocalDate_unsupportedSqlDate_throwsClassCastException() {
        // GIVEN
        java.sql.Date sqlDate = java.sql.Date.valueOf("2022-01-01");
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> ZonedDateTimeConversions.toLocalDate(sqlDate, null));
    }

    @Test
    void toLocalDate_unsupportedYearMonth_throwsClassCastException() {
        // GIVEN
        YearMonth ym = YearMonth.of(2022, 5);
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> ZonedDateTimeConversions.toLocalDate(ym, null));
    }
}