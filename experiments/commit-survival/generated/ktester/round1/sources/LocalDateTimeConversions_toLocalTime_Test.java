package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.*;
import org.junit.jupiter.params.provider.*;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.sql.Timestamp;
import java.time.format.DateTimeParseException;
import java.util.*;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class LocalDateTimeConversions_toLocalTime_Test {

    @Mock
    private Converter // mocked Converter used by the static method
    mockConverter;

    static Stream<Arguments> stringIsoTimeProvider() {
        return Stream.of(Arguments.of("String containing only time should be parsed to LocalTime 13:45:30.", "13:45:30", LocalTime.of(13, 45, 30)), Arguments.of("ISO_LOCAL_DATE_TIME string should be parsed and the time part extracted.", "2023-08-15T13:45:30", LocalTime.of(13, 45, 30)), Arguments.of("ISO_INSTANT string with UTC zone should be parsed and converted to LocalTime (UTC).", "2023-08-15T13:45:30Z", LocalTime.of(13, 45, 30)), Arguments.of("ISO_LOCAL_DATE_TIME string with a +02:00 offset should be converted to UTC first, resulting in 11:45:30.", "2023-08-15T13:45:30+02:00", LocalTime.of(11, 45, 30)), Arguments.of("ISO_LOCAL_DATE_TIME string with a -04:00 offset should be normalized to UTC, yielding 17:45:30.", "2023-08-15T13:45:30-04:00", LocalTime.of(17, 45, 30)), Arguments.of("ISO_LOCAL_TIME string without seconds should be parsed successfully, producing 13:45:00.", "13:45", LocalTime.of(13, 45, 0)));
    }

    static Stream<Arguments> stringExceptionProvider() {
        return Stream.of(Arguments.of("String containing only a date (no time) is not a valid time representation.", "2023-08-15", IllegalArgumentException.class), Arguments.of("Malformed time string should result in a DateTimeParseException.", "not-a-date-time", DateTimeParseException.class));
    }

    static Stream<Arguments> dateAndTimestampProvider() {
        Instant instant = Instant.parse("2023-08-15T13:45:30Z");
        return Stream.of(Arguments.of("Date representing an instant should be converted to LocalTime (UTC).", Date.from(instant), LocalTime.of(13, 45, 30)), Arguments.of("SQL Timestamp should be converted to LocalTime preserving the time component.", Timestamp.valueOf("2023-08-15 13:45:30"), LocalTime.of(13, 45, 30)));
    }

    static Stream<Arguments> calendarProvider() {
        // UTC calendar
        Calendar utcCal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        utcCal.set(2023, Calendar.AUGUST, 15, 13, 45, 30);
        utcCal.set(Calendar.MILLISECOND, 0);
        // New York calendar (UTC‑4 in August)
        Calendar nyCal = Calendar.getInstance(TimeZone.getTimeZone("America/New_York"));
        nyCal.set(2023, Calendar.AUGUST, 15, 13, 45, 30);
        nyCal.set(Calendar.MILLISECOND, 0);
        return Stream.of(Arguments.of("Calendar set to UTC should yield the same LocalTime.", utcCal, LocalTime.of(13, 45, 30)), Arguments.of("Calendar set to 13:45:30 in New York (UTC‑4) should be converted to UTC time 17:45:30.", nyCal, LocalTime.of(17, 45, 30)));
    }

    static Stream<Arguments> numericEpochProvider() {
        long epochMilli = Instant.parse("2023-08-15T13:45:30Z").toEpochMilli();
        return Stream.of(Arguments.of("Epoch milliseconds as Long should be interpreted as UTC instant and converted to LocalTime.", Long.valueOf(epochMilli), LocalTime.of(13, 45, 30)), Arguments.of("AtomicLong containing epoch milliseconds should behave like Long.", new AtomicLong(epochMilli), LocalTime.of(13, 45, 30)), Arguments.of("BigDecimal containing epoch milliseconds should be treated like a Long and converted to UTC LocalTime.", BigDecimal.valueOf(epochMilli), LocalTime.of(13, 45, 30)), Arguments.of("BigInteger containing epoch milliseconds should be interpreted as UTC instant and yield the correct LocalTime.", BigInteger.valueOf(epochMilli), LocalTime.of(13, 45, 30)), Arguments.of("Integer interpreted as epoch milliseconds should produce the corresponding UTC LocalTime.", // 1,692,101,130 ms = 1970‑01‑20T13:45:30Z
        Integer.valueOf(1692101130), LocalTime.of(13, 45, 30)));
    }

    static Stream<Arguments> java8TemporalProvider() {
        return Stream.of(Arguments.of("LocalDateTime should be converted by extracting its time component.", LocalDateTime.of(2023, 8, 15, 13, 45, 30), LocalTime.of(13, 45, 30)), Arguments.of("ZonedDateTime with UTC zone should return the same LocalTime.", ZonedDateTime.of(2023, 8, 15, 13, 45, 30, 0, ZoneOffset.UTC), LocalTime.of(13, 45, 30)), Arguments.of("OffsetDateTime with -05:00 offset should be normalized to UTC before extracting time, resulting in 18:45:30.", OffsetDateTime.of(2023, 8, 15, 13, 45, 30, 0, ZoneOffset.ofHours(-5)), LocalTime.of(18, 45, 30)), Arguments.of("ZonedDateTime with non‑UTC zone (Europe/Paris) should be normalized to UTC; 13:45:30 CEST => 11:45:30 UTC.", ZonedDateTime.of(2023, 8, 15, 13, 45, 30, 0, ZoneId.of("Europe/Paris")), LocalTime.of(11, 45, 30)), Arguments.of("OffsetDateTime with +03:00 should be shifted back to UTC, resulting in 10:45:30.", OffsetDateTime.of(2023, 8, 15, 13, 45, 30, 0, ZoneOffset.ofHours(3)), LocalTime.of(10, 45, 30)), Arguments.of("When the source object is already a LocalTime, the method should return it unchanged.", LocalTime.of(9, 15, 45), LocalTime.of(9, 15, 45)));
    }

    static Stream<Arguments> invalidInputProvider() {
        return Stream.of(Arguments.of("Passing null should result in a NullPointerException from toZonedDateTime.", null, NullPointerException.class), Arguments.of("Unsupported type (Boolean) should cause an IllegalArgumentException.", Boolean.TRUE, IllegalArgumentException.class), Arguments.of("LocalDate has no time component; conversion to LocalTime should fail with IllegalArgumentException.", LocalDate.of(2023, 8, 15), IllegalArgumentException.class), Arguments.of("java.sql.Date represents only a date; attempting to extract a time should raise IllegalArgumentException.", java.sql.Date.valueOf("2023-08-15"), IllegalArgumentException.class), Arguments.of("Instant is not directly supported by toZonedDateTime; conversion should fail with IllegalArgumentException.", Instant.parse("2023-08-15T13:45:30Z"), IllegalArgumentException.class));
    }

    /**
     * Verify that {@code LocalDateTimeConversions.toLocalTime} delegates to
     * {@code toZonedDateTime} and returns the {@link LocalTime} part of the
     * {@link ZonedDateTime} supplied by the {@link Converter}.
     */
    @Test
    void testToLocalTime_DelegatesToConverterAndReturnsLocalTime() {
        // GIVEN
        // the actual value is irrelevant – the mock will ignore it
        Object anySource = new Object();
        ZonedDateTime expectedZdt = ZonedDateTime.of(2023, 5, 10, 15, 30, 45, 0, ZoneOffset.UTC);
        // stub the Converter so that any conversion request to ZonedDateTime returns our expectedZdt
        when(mockConverter.convert(any(), eq(ZonedDateTime.class))).thenReturn(expectedZdt);
        // WHEN
        LocalTime result = LocalDateTimeConversions.toLocalTime(anySource, mockConverter);
        // THEN
        assertEquals(LocalTime.of(15, 30, 45), result, "The LocalTime returned should be the time component of the stubbed ZonedDateTime");
        // verify that the converter was indeed asked to convert to ZonedDateTime
        verify(mockConverter).convert(any(), eq(ZonedDateTime.class));
    }

    /**
     * Verify the behaviour when the {@link Converter} returns {@code null}
     * for the {@link ZonedDateTime} conversion. The implementation calls
     * {@code toZonedDateTime(...).toLocalTime()}, so a {@code NullPointerException}
     * is expected.
     */
    @Test
    void testToLocalTime_ConverterReturnsNull_ThrowsNPE() {
        // GIVEN
        Object anySource = new Object();
        when(mockConverter.convert(any(), eq(ZonedDateTime.class))).thenReturn(null);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> LocalDateTimeConversions.toLocalTime(anySource, mockConverter), "When the underlying ZonedDateTime conversion yields null, a NullPointerException should be thrown");
    }

    // ---------- String inputs - ISO time formats ----------
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("stringIsoTimeProvider")
    void testStringIsoTimes(String description, Object from, LocalTime expected) {
        LocalTime result = LocalDateTimeConversions.toLocalTime(from, null);
        assertEquals(expected, result, description);
    }

    // ---------- String inputs that should throw ----------
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("stringExceptionProvider")
    void testStringExceptions(String description, Object from, Class<? extends Throwable> expectedException) {
        assertThrows(expectedException, () -> LocalDateTimeConversions.toLocalTime(from, null), description);
    }

    // ---------- java.util.Date and java.sql.Timestamp ----------
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("dateAndTimestampProvider")
    void testDateAndTimestamp(String description, Object from, LocalTime expected) {
        LocalTime result = LocalDateTimeConversions.toLocalTime(from, null);
        assertEquals(expected, result, description);
    }

    // ---------- Calendar instances ----------
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("calendarProvider")
    void testCalendar(String description, Calendar calendar, LocalTime expected) {
        LocalTime result = LocalDateTimeConversions.toLocalTime(calendar, null);
        assertEquals(expected, result, description);
    }

    // ---------- Numeric epoch representations ----------
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("numericEpochProvider")
    void testNumericEpochs(String description, Object from, LocalTime expected) {
        LocalTime result = LocalDateTimeConversions.toLocalTime(from, null);
        assertEquals(expected, result, description);
    }

    // ---------- Java 8 temporal types ----------
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("java8TemporalProvider")
    void testJava8Temporal(String description, Object from, LocalTime expected) {
        LocalTime result = LocalDateTimeConversions.toLocalTime(from, null);
        assertEquals(expected, result, description);
    }

    // ---------- Unsupported or invalid inputs ----------
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("invalidInputProvider")
    void testInvalidInputs(String description, Object from, Class<? extends Throwable> expectedException) {
        assertThrows(expectedException, () -> LocalDateTimeConversions.toLocalTime(from, null), description);
    }
}
