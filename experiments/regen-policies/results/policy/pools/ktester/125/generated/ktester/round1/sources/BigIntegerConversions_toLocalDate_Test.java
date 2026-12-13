package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import java.math.BigInteger;
import java.time.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.time.format.DateTimeParseException;
import java.util.*;
import java.util.stream.Stream;

class BigIntegerConversions_toLocalDate_Test {

    private static Converter converter;

    @BeforeAll
    static void setupBeforeAll() {
        // ConverterOptions is abstract; instantiate an anonymous subclass.
        converter = new Converter(new ConverterOptions() {
        });
    }

    static Stream<Arguments> provideLocalDate() {
        return Stream.of(Arguments.of(LocalDate.of(2023, 3, 15), LocalDate.of(2023, 3, 15)));
    }

    static Stream<Arguments> provideSqlDate() {
        // java.sql.Date is used explicitly to avoid the java.util.Date import conflict.
        return Stream.of(Arguments.of(java.sql.Date.valueOf("2023-03-15"), LocalDate.of(2023, 3, 15)));
    }

    static Stream<Arguments> provideUtilDateUtc() {
        Instant instant = Instant.parse("2023-03-15T10:30:00Z");
        // java.util.Date
        Date date = Date.from(instant);
        LocalDate expected = instant.atZone(ZoneId.systemDefault()).toLocalDate();
        return Stream.of(Arguments.of(date, expected));
    }

    static Stream<Arguments> provideLocalDateTime() {
        LocalDateTime ldt = LocalDateTime.of(2023, 3, 15, 23, 0);
        return Stream.of(Arguments.of(ldt, ldt.toLocalDate()));
    }

    static Stream<Arguments> provideZonedDateTimeCrossMidnight() {
        ZonedDateTime zdt = ZonedDateTime.of(2023, 3, 15, 23, 30, 0, 0, ZoneId.of("America/New_York"));
        // New York is UTC‑5 (or UTC‑4 in DST). At 23:30 on 15 Mar it is already 03:30 UTC on 16 Mar.
        LocalDate expected = LocalDate.of(2023, 3, 16);
        return Stream.of(Arguments.of(zdt, expected));
    }

    static Stream<Arguments> provideOffsetDateTimeCrossYear() {
        OffsetDateTime odt = OffsetDateTime.of(2023, 12, 31, 22, 0, 0, 0, ZoneOffset.ofHours(-2));
        // -02:00 pushes the instant to 2024‑01‑01T00:00Z
        LocalDate expected = LocalDate.of(2024, 1, 1);
        return Stream.of(Arguments.of(odt, expected));
    }

    static Stream<Arguments> provideInstantEpochZero() {
        Instant instant = Instant.ofEpochSecond(0);
        LocalDate expected = instant.atZone(ZoneId.systemDefault()).toLocalDate();
        return Stream.of(Arguments.of(instant, expected));
    }

    static Stream<Arguments> provideCalendar() {
        Calendar calendar = Calendar.getInstance(TimeZone.getTimeZone("GMT"));
        calendar.set(2023, Calendar.FEBRUARY, 28, 23, 59, 59);
        calendar.set(Calendar.MILLISECOND, 0);
        LocalDate expected = LocalDate.of(2023, 2, 28);
        return Stream.of(Arguments.of(calendar, expected));
    }

    static Stream<Arguments> provideLongLeapDay() {
        long epochMilli = LocalDate.of(2024, 2, 29).atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli();
        LocalDate expected = LocalDate.of(2024, 2, 29);
        return Stream.of(Arguments.of(epochMilli, expected));
    }

    static Stream<Arguments> provideIsoString() {
        String iso = "2025-07-04";
        return Stream.of(Arguments.of(iso, LocalDate.of(2025, 7, 4)));
    }

    @Test
    void toLocalDate_givenLocalDate_returnsSameDate() {
        LocalDate expected = LocalDate.of(2023, Month.MARCH, 15);
        LocalDate actual = BigIntegerConversions.toLocalDate(expected, converter);
        assertEquals(expected, actual);
    }

    @Test
    void toLocalDate_givenLocalDateTime_returnsDatePart() {
        LocalDateTime ldt = LocalDateTime.of(2022, Month.DECEMBER, 5, 14, 30, 45);
        LocalDate expected = ldt.toLocalDate();
        LocalDate actual = BigIntegerConversions.toLocalDate(ldt, converter);
        assertEquals(expected, actual);
    }

    @Test
    void toLocalDate_givenZonedDateTime_returnsDatePart() {
        ZonedDateTime zdt = ZonedDateTime.of(2021, 7, 20, 9, 15, 0, 0, ZoneId.of("America/New_York"));
        LocalDate expected = zdt.toLocalDate();
        LocalDate actual = BigIntegerConversions.toLocalDate(zdt, converter);
        assertEquals(expected, actual);
    }

    @Test
    void toLocalDate_givenDate_returnsDateInSystemDefaultZone() {
        // Create a java.util.Date representing 2020‑01‑10 12:34:56 UTC
        Instant instant = Instant.parse("2020-01-10T12:34:56Z");
        // java.util.Date
        Date date = Date.from(instant);
        LocalDate expected = instant.atZone(ZoneId.systemDefault()).toLocalDate();
        LocalDate actual = BigIntegerConversions.toLocalDate(date, converter);
        assertEquals(expected, actual);
    }

    @Test
    void toLocalDate_givenStringIsoDate_returnsParsedDate() {
        String isoDate = "2019-08-23";
        LocalDate expected = LocalDate.parse(isoDate);
        LocalDate actual = BigIntegerConversions.toLocalDate(isoDate, converter);
        assertEquals(expected, actual);
    }

    @Test
    void toLocalDate_givenBigIntegerEpochMilli_returnsDate() {
        // corresponds to 2020‑09‑13T12:26:40Z
        long epochMilli = 1_600_000_000_000L;
        BigInteger bigInt = BigInteger.valueOf(epochMilli);
        Instant instant = Instant.ofEpochMilli(epochMilli);
        LocalDate expected = instant.atZone(ZoneId.systemDefault()).toLocalDate();
        LocalDate actual = BigIntegerConversions.toLocalDate(bigInt, converter);
        assertEquals(expected, actual);
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] LocalDate -> {1}")
    @MethodSource("provideLocalDate")
    void testToLocalDateFromLocalDate(Object from, LocalDate expected) {
        LocalDate actual = BigIntegerConversions.toLocalDate(from, converter);
        assertEquals(expected, actual);
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] java.sql.Date -> {1}")
    @MethodSource("provideSqlDate")
    void testToLocalDateFromSqlDate(Object from, LocalDate expected) {
        LocalDate actual = BigIntegerConversions.toLocalDate(from, converter);
        assertEquals(expected, actual);
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] java.util.Date (UTC) -> {1}")
    @MethodSource("provideUtilDateUtc")
    void testToLocalDateFromUtilDateUtc(Object from, LocalDate expected) {
        LocalDate actual = BigIntegerConversions.toLocalDate(from, converter);
        assertEquals(expected, actual);
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] LocalDateTime -> {1}")
    @MethodSource("provideLocalDateTime")
    void testToLocalDateFromLocalDateTime(Object from, LocalDate expected) {
        LocalDate actual = BigIntegerConversions.toLocalDate(from, converter);
        assertEquals(expected, actual);
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] ZonedDateTime (cross‑midnight) -> {1}")
    @MethodSource("provideZonedDateTimeCrossMidnight")
    void testToLocalDateFromZonedDateTimeCrossMidnight(Object from, LocalDate expected) {
        LocalDate actual = BigIntegerConversions.toLocalDate(from, converter);
        assertEquals(expected, actual);
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] OffsetDateTime (cross‑year) -> {1}")
    @MethodSource("provideOffsetDateTimeCrossYear")
    void testToLocalDateFromOffsetDateTimeCrossYear(Object from, LocalDate expected) {
        LocalDate actual = BigIntegerConversions.toLocalDate(from, converter);
        assertEquals(expected, actual);
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] Instant epoch‑zero -> {1}")
    @MethodSource("provideInstantEpochZero")
    void testToLocalDateFromInstantEpochZero(Object from, LocalDate expected) {
        LocalDate actual = BigIntegerConversions.toLocalDate(from, converter);
        assertEquals(expected, actual);
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] Calendar (GMT) -> {1}")
    @MethodSource("provideCalendar")
    void testToLocalDateFromCalendar(Object from, LocalDate expected) {
        LocalDate actual = BigIntegerConversions.toLocalDate(from, converter);
        assertEquals(expected, actual);
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] Long epoch‑millis (leap day) -> {1}")
    @MethodSource("provideLongLeapDay")
    void testToLocalDateFromLongLeapDay(Object from, LocalDate expected) {
        LocalDate actual = BigIntegerConversions.toLocalDate(from, converter);
        assertEquals(expected, actual);
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] ISO‑8601 string -> {1}")
    @MethodSource("provideIsoString")
    void testToLocalDateFromIsoString(Object from, LocalDate expected) {
        LocalDate actual = BigIntegerConversions.toLocalDate(from, converter);
        assertEquals(expected, actual);
    }

    // -----------------------------------------------------------------
    @Test
    void testToLocalDateFromNull() {
        assertNull(BigIntegerConversions.toLocalDate(null, converter), "Converting a null source should return null");
    }

    // -----------------------------------------------------------------
//     @Test
//     void testToLocalDateFromUnsupportedType() {
//         assertThrows(ConversionException.class, () -> BigIntegerConversions.toLocalDate(Boolean.TRUE, converter), "Unsupported source type must cause ConversionException");
//     }

    // -----------------------------------------------------------------
    @Test
    void testToLocalDateFromInvalidIsoString() {
        String invalid = "2025-02-30";
        assertThrows(DateTimeParseException.class, () -> BigIntegerConversions.toLocalDate(invalid, converter), "Invalid ISO‑8601 date should raise DateTimeParseException");
    }

    // -----------------------------------------------------------------
    @Test
    void testToLocalDateFromMalformedString() {
        String malformed = "not-a-date";
        assertThrows(DateTimeParseException.class, () -> BigIntegerConversions.toLocalDate(malformed, converter), "Non‑date string must raise DateTimeParseException");
    }

    // -----------------------------------------------------------------
//     @Test
//     void testToLocalDateFromUnsupportedCollection() {
//         List<Integer> list = Arrays.asList(1, 2, 3);
//         assertThrows(ConversionException.class, () -> BigIntegerConversions.toLocalDate(list, converter), "Collections are not supported for date conversion");
//     }

    // -----------------------------------------------------------------
    @Test
    void testToLocalDateFromOutOfRangeLong() {
        Long outOfRange = Long.MAX_VALUE;
        assertThrows(DateTimeException.class, () -> BigIntegerConversions.toLocalDate(outOfRange, converter), "Out‑of‑range epoch‑millis should raise DateTimeException");
    }
}