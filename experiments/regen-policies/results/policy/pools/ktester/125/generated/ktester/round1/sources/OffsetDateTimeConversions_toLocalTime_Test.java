package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.time.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.format.DateTimeParseException;
import java.util.*;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Stream;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.sql.Timestamp;

@ExtendWith(MockitoExtension.class)
class OffsetDateTimeConversions_toLocalTime_Test {

    /**
     * The Converter used for all tests.
     */
    private static Converter converter;

    @BeforeAll
    static void setupBeforeAll() {
        // The Converter now requires a ConverterOptions instance.
//         converter = new Converter(new ConverterOptions());
    }

    @AfterAll
    static void teardownAfterAll() {
        // Release the static reference.
        converter = null;
    }

    static Stream<Arguments> validConversions() {
        return Stream.of(// OffsetDateTime
        Arguments.of("Convert an OffsetDateTime instance; the method should return the same local time component (10:15:30).", OffsetDateTime.parse("2023-08-15T10:15:30+02:00"), LocalTime.of(10, 15, 30)), // ZonedDateTime
        Arguments.of("Convert a ZonedDateTime with a specific zone; the local time part (23:45) must be extracted unchanged.", ZonedDateTime.parse("2023-08-15T23:45:00-04:00[America/New_York]"), LocalTime.of(23, 45, 0)), // LocalDateTime (treated as system default zone)
        Arguments.of("Convert a plain LocalDateTime; the method should treat it as if it were in the system default zone and return its time component.", LocalDateTime.of(2023, 8, 15, 5, 30, 45), LocalTime.of(5, 30, 45)), // java.sql.Timestamp
        Arguments.of("Convert a java.sql.Timestamp; the timestamp is interpreted as an instant in the default zone and the local time 12:34:56 is returned.", Timestamp.valueOf("2023-08-15 12:34:56.0"), LocalTime.of(12, 34, 56)), // Long epoch milliseconds
        Arguments.of("Convert a Long representing epoch milliseconds (2023‑08‑15T00:00:00Z); the resulting LocalTime should be 00:00:00 in the default zone.", Long.valueOf(1692105600000L), Instant.ofEpochMilli(1692105600000L).atZone(ZoneId.systemDefault()).toLocalTime()), // ISO‑8601 string with offset
        Arguments.of("Convert an ISO‑8601 string with offset; the parser should extract the local time part (14:20:30).", "2023-08-15T14:20:30+01:00", LocalTime.of(14, 20, 30)));
    }

    static Stream<Arguments> localTimeAndOffsetTimeConversions() {
        return Stream.of(Arguments.of("Passing a LocalTime should return the same LocalTime unchanged.", LocalTime.of(9, 45, 30), LocalTime.of(9, 45, 30)), Arguments.of("OffsetTime is converted; the offset is ignored and only the local time part is kept.", OffsetTime.parse("13:20:15+03:00"), LocalTime.of(13, 20, 15)));
    }

    static Stream<Arguments> dateAndCalendarConversions() {
        // Helper to create a Calendar in UTC set to the same epoch instant.
        Calendar utcCal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        utcCal.setTimeInMillis(1692105600000L);
        return Stream.of(Arguments.of("java.util.Date representing 2023‑08‑15T00:00:00Z should yield midnight in the default (UTC) zone.", new Date(1692105600000L), Instant.ofEpochMilli(1692105600000L).atZone(ZoneId.systemDefault()).toLocalTime()), Arguments.of("java.sql.Date (date‑only) is treated as midnight of that day.", java.sql.Date.valueOf("2023-08-15"), LocalDate.of(2023, 8, 15).atStartOfDay(ZoneId.systemDefault()).toLocalTime()), Arguments.of("Calendar set to the same epoch instant in UTC should produce midnight local time.", utcCal, Instant.ofEpochMilli(1692105600000L).atZone(ZoneId.systemDefault()).toLocalTime()));
    }

    static Stream<Arguments> numericConversions() {
        return Stream.of(Arguments.of("AtomicLong holding epoch milliseconds is interpreted as an instant and converted to local time.", new AtomicLong(1692105600000L), Instant.ofEpochMilli(1692105600000L).atZone(ZoneId.systemDefault()).toLocalTime()), Arguments.of("BigDecimal representing epoch milliseconds is converted similarly to Long.", new BigDecimal(1692105600000L), Instant.ofEpochMilli(1692105600000L).atZone(ZoneId.systemDefault()).toLocalTime()), Arguments.of("BigInteger holding epoch milliseconds yields midnight local time.", BigInteger.valueOf(1692105600000L), Instant.ofEpochMilli(1692105600000L).atZone(ZoneId.systemDefault()).toLocalTime()));
    }

    static Stream<Arguments> stringVariations() {
        return Stream.of(Arguments.of("ISO‑8601 string without offset is parsed as a local date‑time; only the time part is returned.", "2023-08-15T08:15:00", LocalTime.of(8, 15, 0)), Arguments.of("Time‑only string is parsed directly to a LocalTime.", "15:45:30", LocalTime.of(15, 45, 30)));
    }

    static Stream<Arguments> errorHandling() {
        return Stream.of(// null case already covered by a dedicated test; we keep it here for completeness
        Arguments.of("A null source should result in a null return value rather than throwing.", null, null), Arguments.of("An unsupported type (Boolean) should cause a DateTimeException indicating conversion failure.", Boolean.TRUE, DateTimeException.class));
    }

    static Stream<Arguments> parsingErrors() {
        return Stream.of(Arguments.of("String has an impossible date (Feb 30); parsing should fail with DateTimeParseException.", "2023-02-30T10:00:00+01:00", DateTimeParseException.class), Arguments.of("Completely non‑date string cannot be parsed; expect DateTimeParseException.", "not-a-date-time", DateTimeParseException.class), Arguments.of("Empty string is not a valid date‑time representation; parsing should throw DateTimeParseException.", "", DateTimeParseException.class));
    }

    static Stream<Arguments> unsupportedNumeric() {
        return Stream.of(Arguments.of("Double value representing epoch milliseconds is not an accepted numeric type; conversion should raise IllegalArgumentException.", Double.valueOf(1692105600000.0), IllegalArgumentException.class), Arguments.of("Float value is not supported for epoch‑millisecond conversion; expect IllegalArgumentException.", Float.valueOf(1692105600000.0f), IllegalArgumentException.class));
    }

    static Stream<Arguments> unsupportedObjects() {
        return Stream.of(Arguments.of("Arbitrary object type cannot be converted; method should throw DateTimeException.", new Object(), DateTimeException.class), Arguments.of("UUID is not a recognized temporal source; conversion should result in DateTimeException.", UUID.randomUUID(), DateTimeException.class));
    }

    static Stream<Arguments> invalidTemporal() {
        return Stream.of(Arguments.of("LocalDate lacks a time component; converting to LocalTime via toZonedDateTime should fail with DateTimeException.", LocalDate.of(2023, 8, 15), DateTimeException.class), Arguments.of("YearMonth does not contain time information; conversion should throw DateTimeException.", YearMonth.of(2023, 8), DateTimeException.class));
    }

    /**
     * Verify that an {@link OffsetDateTime} is converted to its {@link LocalTime}
     * correctly.
     */
    @Test
    void toLocalTime_fromOffsetDateTime_returnsLocalTime() {
        // GIVEN
        LocalTime expected = LocalTime.of(13, 45, 30, 123_456_789);
        OffsetDateTime odt = OffsetDateTime.of(LocalDate.of(2023, 5, 17), expected, ZoneOffset.ofHours(2));
        // WHEN
        LocalTime actual = OffsetDateTimeConversions.toLocalTime(odt, converter);
        // THEN
        assertEquals(expected, actual, "The LocalTime extracted from OffsetDateTime must match the original time component.");
    }

    /**
     * Verify that a {@link ZonedDateTime} is converted to its {@link LocalTime}
     * correctly.
     */
    @Test
    void toLocalTime_fromZonedDateTime_returnsLocalTime() {
        // GIVEN
        LocalTime expected = LocalTime.of(9, 15, 0);
        ZonedDateTime zdt = ZonedDateTime.of(LocalDate.of(2022, 12, 31), expected, ZoneId.of("Europe/Paris"));
        // WHEN
        LocalTime actual = OffsetDateTimeConversions.toLocalTime(zdt, converter);
        // THEN
        assertEquals(expected, actual, "The LocalTime extracted from ZonedDateTime must equal the original time component.");
    }

    /**
     * Verify that an {@link Instant} is converted to {@link LocalTime} using the
     * system default time‑zone.
     */
    @Test
    void toLocalTime_fromInstant_returnsLocalTimeInSystemZone() {
        // GIVEN
        Instant instant = Instant.parse("2021-03-14T02:30:15.500Z");
        // The expected LocalTime depends on the JVM default zone.
        ZoneId systemZone = ZoneId.systemDefault();
        LocalTime expected = instant.atZone(systemZone).toLocalTime();
        // WHEN
        LocalTime actual = OffsetDateTimeConversions.toLocalTime(instant, converter);
        // THEN
        assertEquals(expected, actual, "Conversion from Instant should yield the LocalTime of the same instant in the system default zone.");
    }

    /**
     * Verify that a {@link java.util.Date} is converted correctly.
     */
    @Test
    void toLocalTime_fromDate_returnsLocalTimeInSystemZone() {
        // GIVEN
        // Date representing 2020‑01‑01T12:34:56.789Z
        Date date = Date.from(Instant.parse("2020-01-01T12:34:56.789Z"));
        ZoneId systemZone = ZoneId.systemDefault();
        LocalTime expected = date.toInstant().atZone(systemZone).toLocalTime();
        // WHEN
        LocalTime actual = OffsetDateTimeConversions.toLocalTime(date, converter);
        // THEN
        assertEquals(expected, actual, "Conversion from java.util.Date should produce the LocalTime in the system default zone.");
    }

    /**
     * Verify that a {@code null} source returns {@code null}.
     */
    @Test
    void toLocalTime_fromNull_returnsNull() {
        // GIVEN
        Object source = null;
        // WHEN
        LocalTime actual = OffsetDateTimeConversions.toLocalTime(source, converter);
        // THEN
        assertNull(actual, "Converting a null source should result in null.");
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("validConversions")
    void toLocalTime_validConversions(String description, Object input, LocalTime expected) {
        LocalTime actual = OffsetDateTimeConversions.toLocalTime(input, converter);
        assertEquals(expected, actual, description);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("localTimeAndOffsetTimeConversions")
    void toLocalTime_localAndOffsetTime(String description, Object input, LocalTime expected) {
        LocalTime actual = OffsetDateTimeConversions.toLocalTime(input, converter);
        assertEquals(expected, actual, description);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("dateAndCalendarConversions")
    void toLocalTime_dateAndCalendar(String description, Object input, LocalTime expected) {
        LocalTime actual = OffsetDateTimeConversions.toLocalTime(input, converter);
        assertEquals(expected, actual, description);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("numericConversions")
    void toLocalTime_numeric(String description, Object input, LocalTime expected) {
        LocalTime actual = OffsetDateTimeConversions.toLocalTime(input, converter);
        assertEquals(expected, actual, description);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("stringVariations")
    void toLocalTime_stringVariations(String description, Object input, LocalTime expected) {
        LocalTime actual = OffsetDateTimeConversions.toLocalTime(input, converter);
        assertEquals(expected, actual, description);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("errorHandling")
    void toLocalTime_errorHandling(String description, Object input, Class<? extends Throwable> expectedException) {
        assertThrows(expectedException, () -> OffsetDateTimeConversions.toLocalTime(input, converter), description);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("parsingErrors")
    void toLocalTime_parsingErrors(String description, Object input, Class<? extends Throwable> expectedException) {
        assertThrows(expectedException, () -> OffsetDateTimeConversions.toLocalTime(input, converter), description);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("unsupportedNumeric")
    void toLocalTime_unsupportedNumeric(String description, Object input, Class<? extends Throwable> expectedException) {
        assertThrows(expectedException, () -> OffsetDateTimeConversions.toLocalTime(input, converter), description);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("unsupportedObjects")
    void toLocalTime_unsupportedObjects(String description, Object input, Class<? extends Throwable> expectedException) {
        assertThrows(expectedException, () -> OffsetDateTimeConversions.toLocalTime(input, converter), description);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("invalidTemporal")
    void toLocalTime_invalidTemporal(String description, Object input, Class<? extends Throwable> expectedException) {
        assertThrows(expectedException, () -> OffsetDateTimeConversions.toLocalTime(input, converter), description);
    }
}