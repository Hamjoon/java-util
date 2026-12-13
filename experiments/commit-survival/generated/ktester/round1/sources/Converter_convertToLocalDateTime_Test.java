package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.time.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.lang.reflect.*;
import java.math.BigDecimal;
import java.sql.*;
import java.time.format.DateTimeParseException;
import java.util.*;
import java.util.stream.Stream;

class Converter_convertToLocalDateTime_Test {

    /**
     * Provides a stream of arguments where the first element is the object to be
     * converted and the second element is the expected {@link LocalDateTime}.
     */
    private static Stream<Arguments> successfulConversionProvider() {
        ZoneId systemZone = ZoneId.systemDefault();
        // Date epoch (0)
        java.util.Date epochDate = new java.util.Date(0L);
        LocalDateTime epochLdt = LocalDateTime.ofInstant(epochDate.toInstant(), systemZone);
        // Calendar instance set to 2020‑01‑02 03:04:05 GMT
        Calendar calGmt = Calendar.getInstance(TimeZone.getTimeZone("GMT"));
        calGmt.clear();
        calGmt.set(2020, Calendar.JANUARY, 2, 3, 4, 5);
        LocalDateTime calGmtLdt = LocalDateTime.ofInstant(calGmt.toInstant(), systemZone);
        // Calendar DST transition (America/New_York, 2021‑11‑07 01:30)
        Calendar calDst = Calendar.getInstance(TimeZone.getTimeZone("America/New_York"));
        calDst.clear();
        calDst.set(2021, Calendar.NOVEMBER, 7, 1, 30, 0);
        // The calendar will resolve the ambiguous hour to the earlier offset (EDT)
        LocalDateTime calDstLdt = LocalDateTime.ofInstant(calDst.toInstant(), systemZone);
        // Instant 2021‑06‑01T00:00:00Z
        Instant instant = Instant.ofEpochSecond(1622505600L);
        LocalDateTime instantLdt = LocalDateTime.ofInstant(instant, systemZone);
        // OffsetDateTime 2022‑03‑04T05:06:07+03:00 (offset discarded)
        OffsetDateTime odt = OffsetDateTime.parse("2022-03-04T05:06:07+03:00");
        LocalDateTime odtLdt = odt.toLocalDateTime();
        // java.sql.Date (date‑only)
        java.sql.Date sqlDate = java.sql.Date.valueOf("2020-12-31");
        LocalDateTime sqlDateLdt = sqlDate.toLocalDate().atStartOfDay();
        // String ISO‑8601 without offset, nanosecond precision
        String isoNanos = "2022-01-01T10:20:30.123456789";
        LocalDateTime isoNanosLdt = LocalDateTime.parse(isoNanos);
        // Simple ISO string
        String isoSimple = "2024-02-29T12:00:00";
        LocalDateTime isoSimpleLdt = LocalDateTime.parse(isoSimple);
        // Timestamp with nanoseconds
        Timestamp ts = Timestamp.valueOf(LocalDateTime.of(2021, 2, 3, 4, 5, 6, 7_000_000));
        // ZonedDateTime (zone discarded)
        ZonedDateTime zdt = ZonedDateTime.of(2024, 7, 19, 14, 45, 30, 0, ZoneId.of("America/New_York"));
        // LocalDate (start of day)
        LocalDate localDate = LocalDate.of(2022, 12, 31);
        LocalDateTime localDateLdt = localDate.atStartOfDay();
        // OffsetTime is NOT supported – will be in exception group.
        return Stream.of(// Null already covered separately.
        Arguments.of(LocalDateTime.of(2022, 5, 10, 14, 30, 45), LocalDateTime.of(2022, 5, 10, 14, 30, 45)), Arguments.of(epochDate, epochLdt), Arguments.of(ts, ts.toLocalDateTime()), Arguments.of(localDate, localDateLdt), Arguments.of(zdt, zdt.toLocalDateTime()), Arguments.of(calGmt, calGmtLdt), Arguments.of(isoSimple, isoSimpleLdt), Arguments.of(instant, instantLdt), Arguments.of(odt, odtLdt), Arguments.of(sqlDate, sqlDateLdt), Arguments.of(calDst, calDstLdt), Arguments.of(isoNanos, isoNanosLdt));
    }

    /**
     * Provides inputs that are expected to cause an exception when converted.
     * The second argument is the exact exception class that should be thrown.
     */
    private static Stream<Arguments> exceptionConversionProvider() {
        // java.sql.Time (time‑only)
        java.sql.Time sqlTime = java.sql.Time.valueOf("12:34:56");
        // OffsetTime (time‑only with offset)
        OffsetTime offsetTime = OffsetTime.parse("12:34:56+02:00");
        // Unsupported numeric type
        Integer integer = 12345;
        // Unsupported temporal types
        Year year = Year.of(2022);
        YearMonth yearMonth = YearMonth.of(2022, 5);
        MonthDay monthDay = MonthDay.of(2, 29);
        ZoneId zoneId = ZoneId.of("Europe/Paris");
        Boolean bool = true;
        Object arbitrary = new Object();
        // Invalid strings
        String unparsable = "not-a-date";
        String empty = "";
        String impossible = "2022-02-30T10:00:00";
        String offsetString = "2022-01-01T10:20:30+02:00";
        return Stream.of(Arguments.of(sqlTime, IllegalArgumentException.class), Arguments.of(offsetTime, IllegalArgumentException.class), Arguments.of(integer, IllegalArgumentException.class), Arguments.of(year, IllegalArgumentException.class), Arguments.of(yearMonth, IllegalArgumentException.class), Arguments.of(monthDay, IllegalArgumentException.class), Arguments.of(zoneId, IllegalArgumentException.class), Arguments.of(bool, IllegalArgumentException.class), Arguments.of(arbitrary, IllegalArgumentException.class), Arguments.of(unparsable, DateTimeParseException.class), Arguments.of(empty, DateTimeParseException.class), Arguments.of(impossible, DateTimeParseException.class), Arguments.of(offsetString, DateTimeParseException.class));
    }

    @Test
    void convertNullReturnsNull() {
        // given
        Object input = null;
        // when
        LocalDateTime result = Converter.convertToLocalDateTime(input);
        // then
        assertNull(result, "Converting null should return null");
    }

    @Test
    void convertLocalDateTimeReturnsSameInstance() {
        // given
        LocalDateTime now = LocalDateTime.of(2023, 3, 15, 10, 20, 30, 123_456_789);
        Object input = now;
        // when
        LocalDateTime result = Converter.convertToLocalDateTime(input);
        // then
        assertEquals(now, result, "Converting a LocalDateTime should return an equal value");
    }

    @Test
    void convertDateToLocalDateTime() {
        // given: epoch milliseconds 1 600 000 000 000L => 2020‑09‑13T12:26:40Z
        java.util.Date date = new java.util.Date(1_600_000_000_000L);
        Object input = date;
        // when
        LocalDateTime result = Converter.convertToLocalDateTime(input);
        // then
        // The conversion uses the system default zone. To make the assertion deterministic,
        // we compute the expected LocalDateTime using the same zone.
        ZoneId zone = ZoneId.systemDefault();
        LocalDateTime expected = LocalDateTime.ofInstant(date.toInstant(), zone);
        assertEquals(expected, result, "Date should be converted to the correct LocalDateTime");
    }

    @Test
    void convertTimestampToLocalDateTime() {
        // given: Timestamp representing 2021‑02‑03T04:05:06.007
        Timestamp ts = Timestamp.valueOf(LocalDateTime.of(2021, 2, 3, 4, 5, 6, 7_000_000));
        Object input = ts;
        // when
        LocalDateTime result = Converter.convertToLocalDateTime(input);
        // then
        LocalDateTime expected = ts.toLocalDateTime();
        assertEquals(expected, result, "Timestamp should be converted to an equal LocalDateTime");
    }

    @Test
    void convertLocalDateToLocalDateTime() {
        // given
        LocalDate date = LocalDate.of(2022, 12, 31);
        Object input = date;
        // when
        LocalDateTime result = Converter.convertToLocalDateTime(input);
        // then
        // Conversion should treat the date as start of day (midnight) in the system default zone.
        LocalDateTime expected = date.atStartOfDay();
        assertEquals(expected, result, "LocalDate should be converted to start‑of‑day LocalDateTime");
    }

    @Test
    void convertZonedDateTimeToLocalDateTime() {
        // given
        ZonedDateTime zdt = ZonedDateTime.of(2024, 7, 19, 14, 45, 30, 0, ZoneId.of("America/New_York"));
        Object input = zdt;
        // when
        LocalDateTime result = Converter.convertToLocalDateTime(input);
        // then
        // The conversion discards the zone, keeping the local date‑time fields.
        LocalDateTime expected = zdt.toLocalDateTime();
        assertEquals(expected, result, "ZonedDateTime should be converted to its LocalDateTime part");
    }

    @ParameterizedTest(name = "[{index}] convert {0} → {1}")
    @MethodSource("successfulConversionProvider")
    void convertToLocalDateTime_success(Object input, LocalDateTime expected) {
        LocalDateTime result = Converter.convertToLocalDateTime(input);
        assertEquals(expected, result, () -> "Conversion of " + input.getClass().getSimpleName() + " did not produce the expected LocalDateTime");
    }

    @ParameterizedTest(name = "[{index}] convert {0} throws {1}")
    @MethodSource("exceptionConversionProvider")
    void convertToLocalDateTime_exceptions(Object input, Class<? extends Throwable> expectedException) {
        assertThrows(expectedException, () -> Converter.convertToLocalDateTime(input), () -> "Expected " + expectedException.getSimpleName() + " when converting " + input);
    }
}
