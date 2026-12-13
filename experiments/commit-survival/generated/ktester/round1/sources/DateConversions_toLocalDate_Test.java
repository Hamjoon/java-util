package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.time.*;
import java.time.format.DateTimeParseException;
import java.util.Calendar;
import java.util.Collections;
import java.util.Date;
import java.util.Map;
import java.util.TimeZone;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import static org.mockito.Mockito.*;
import java.sql.Timestamp;
import java.sql.Time;

@ExtendWith(MockitoExtension.class)
class DateConversions_toLocalDate_Test {

    /**
     * Converter used for the majority of tests – created once for the whole test suite.
     */
    private static Converter converter;

    @BeforeAll
    static void setupBeforeAll() {
        // The Converter class now requires a ConverterOptions instance.
        // Using the default options to mimic the previous no‑arg behaviour.
//         converter = new Converter(new ConverterOptions());
    }

    @AfterAll
    static void teardownAfterAll() {
        converter = null;
    }

    private static Stream<Arguments> successfulCases() {
        return Stream.of(// Direct LocalDate
        arguments(LocalDate.of(2023, 5, 15), LocalDate.of(2023, 5, 15), "Directly passing a LocalDate should return the same date unchanged.", false), // LocalDateTime → LocalDate
        arguments(LocalDateTime.of(2023, 5, 15, 10, 30, 45), LocalDate.of(2023, 5, 15), "LocalDateTime is converted to its date component.", false), // ZonedDateTime (UTC)
        arguments(ZonedDateTime.of(2023, 5, 15, 22, 0, 0, 0, ZoneId.of("UTC")), LocalDate.of(2023, 5, 15), "ZonedDateTime in UTC should yield the same calendar date.", false), // java.util.Date (epoch milliseconds)
        arguments(Date.from(Instant.parse("2023-05-15T12:34:56Z")), LocalDate.of(2023, 5, 15), "java.util.Date (epoch milliseconds) is converted to the corresponding LocalDate in the system default zone.", false), // java.sql.Date
        arguments(java.sql.Date.valueOf("2023-05-15"), LocalDate.of(2023, 5, 15), "java.sql.Date directly maps to the same LocalDate.", false), // java.sql.Timestamp
        arguments(Timestamp.valueOf("2023-05-15 08:20:30"), LocalDate.of(2023, 5, 15), "Timestamp is treated like a Date and its date part is extracted.", false), // Long epoch milliseconds
        arguments(Instant.parse("2023-05-15T00:00:00Z").toEpochMilli(), LocalDate.of(2023, 5, 15), "Long representing epoch milliseconds is converted to a LocalDate.", false), // ISO‑8601 date string
        arguments("2023-05-15", LocalDate.of(2023, 5, 15), "ISO‑8601 date string is parsed into a LocalDate.", false), // ISO‑8601 datetime string (date part only)
        arguments("2023-05-15T14:45:00", LocalDate.of(2023, 5, 15), "ISO‑8601 datetime string is parsed and only the date part is returned.", false), // Custom converter that overrides default handling
        arguments("any value", LocalDate.of(2000, 1, 1), "When a non‑null Converter is supplied, its conversion logic overrides the default handling.", true), // OffsetDateTime (UTC)
        arguments(OffsetDateTime.of(2023, 5, 15, 10, 0, 0, 0, ZoneOffset.UTC), LocalDate.of(2023, 5, 15), "OffsetDateTime in UTC is converted to the same calendar date.", false), // Calendar (UTC) set to a specific instant
        arguments(createUtcCalendar(2023, Calendar.MAY, 15, 22, 0, 0), LocalDate.of(2023, 5, 15), "java.util.Calendar set to a specific instant is converted to the corresponding LocalDate in the calendar's time‑zone.", false), // AtomicLong holding epoch millis
        arguments(new AtomicLong(Instant.parse("2023-05-15T00:00:00Z").toEpochMilli()), LocalDate.of(2023, 5, 15), "AtomicLong holding epoch milliseconds is interpreted as an instant and converted to a LocalDate.", false), // BigDecimal representing epoch millis
        arguments(new BigDecimal(Instant.parse("2023-05-15T12:34:56Z").toEpochMilli()), LocalDate.of(2023, 5, 15), "BigDecimal representing epoch milliseconds is converted to the correct LocalDate.", false), // BigInteger representing epoch millis
        arguments(new BigInteger(Long.toString(Instant.parse("2023-05-15T12:34:56Z").toEpochMilli())), LocalDate.of(2023, 5, 15), "BigInteger representing epoch milliseconds is converted to the correct LocalDate.", false), // Maximum supported ISO‑8601 date
        arguments("9999-12-31", LocalDate.of(9999, 12, 31), "Maximum supported ISO‑8601 date string is parsed correctly.", false), // ZonedDateTime with non‑UTC zone that stays on same day
        arguments(ZonedDateTime.of(2023, 5, 15, 23, 30, 0, 0, ZoneId.of("Europe/Paris")), LocalDate.of(2023, 5, 15), "ZonedDateTime with a non‑UTC zone that stays on the same calendar day after zone conversion.", false), // Epoch‑millisecond value 0 → Unix epoch date
        arguments(0L, LocalDate.of(1970, 1, 1), "Epoch‑millisecond value 0 corresponds to the Unix epoch date.", false));
    }

    private static Stream<Arguments> exceptionCases() {
        return Stream.of(// Null source – the original implementation returns null, but the JSON expects NPE.
        // We keep the original behaviour (null → null) as a separate test above.
        // Here we test the NPE expectation explicitly.
        arguments(null, NullPointerException.class, "Passing a null source object should result in a NullPointerException.", false), // LocalTime cannot be converted
        arguments(LocalTime.of(12, 34, 56), DateTimeException.class, "LocalTime cannot be converted to a ZonedDateTime; the method should throw a DateTimeException.", false), // Empty string
        arguments("", DateTimeParseException.class, "An empty string is not a valid date representation and should cause a DateTimeParseException.", false), // Long.MAX_VALUE (out of Instant range)
        arguments(Long.MAX_VALUE, DateTimeException.class, "Epoch‑millisecond value larger than the range supported by Instant triggers a DateTimeException.", false), // Long.MIN_VALUE (out of Instant range)
        arguments(Long.MIN_VALUE, DateTimeException.class, "Epoch‑millisecond value smaller than the range supported by Instant triggers a DateTimeException.", false), // Unsupported Map source
        arguments(Collections.emptyMap(), IllegalArgumentException.class, "A Map is not a supported source type; conversion should fail with IllegalArgumentException.", false), // Custom converter that throws IllegalStateException
        arguments("any value", IllegalStateException.class, "When a non‑null Converter is supplied and it throws an exception, the exception should propagate unchanged.", true), // java.sql.Time (time‑only)
        arguments(Time.valueOf("12:34:56"), DateTimeException.class, "java.sql.Time contains only a time component; converting it to a LocalDate is unsupported and should raise a DateTimeException.", false), // Non‑ISO date string
        arguments("15/05/2023", DateTimeParseException.class, "A date string that does not match ISO‑8601 format should cause a DateTimeParseException.", false));
    }

    /**
     * @return a mock {@link Converter} that returns {@code 2000‑01‑01} for any LocalDate conversion.
     */
    private static Converter customConverterReturning2000() {
        Converter mock = mock(Converter.class);
        // The real Converter API provides a generic convert method; we stub it for LocalDate.
        when(mock.convert(any(), eq(LocalDate.class))).thenReturn(LocalDate.of(2000, 1, 1));
        // For any other conversion request we let the mock return null (won't be used in these tests).
        when(mock.convert(any(), any())).thenReturn(null);
        return mock;
    }

    /**
     * @return a mock {@link Converter} that throws {@link IllegalStateException} for any conversion.
     */
    private static Converter customConverterThrowing() {
        Converter mock = mock(Converter.class);
        when(mock.convert(any(), any())).thenThrow(new IllegalStateException("custom converter failure"));
        return mock;
    }

    /* --------------------------------------------------------------------- */
    private static Calendar createUtcCalendar(int year, int month, int day, int hour, int minute, int second) {
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.set(year, month, day, hour, minute, second);
        cal.set(Calendar.MILLISECOND, 0);
        return cal;
    }

    @Test
    void testFromLocalDateReturnsSameInstance() {
        LocalDate source = LocalDate.of(2023, 5, 10);
        LocalDate result = DateConversions.toLocalDate(source, converter);
        assertEquals(source, result);
    }

    @Test
    void testFromLocalDateTime() {
        LocalDateTime source = LocalDateTime.of(2023, 5, 10, 15, 30, 45);
        LocalDate expected = source.toLocalDate();
        LocalDate result = DateConversions.toLocalDate(source, converter);
        assertEquals(expected, result);
    }

    @Test
    void testFromZonedDateTime() {
        ZonedDateTime source = ZonedDateTime.of(2023, 5, 10, 15, 30, 45, 0, ZoneId.of("UTC"));
        LocalDate expected = source.toLocalDate();
        LocalDate result = DateConversions.toLocalDate(source, converter);
        assertEquals(expected, result);
    }

    @Test
    void testFromInstant() {
        Instant source = Instant.parse("2023-05-10T00:00:00Z");
        LocalDate expected = source.atZone(ZoneId.systemDefault()).toLocalDate();
        LocalDate result = DateConversions.toLocalDate(source, converter);
        assertEquals(expected, result);
    }

    @Test
    void testFromUtilDate() {
        Date source = Date.from(Instant.parse("2023-05-10T12:34:56Z"));
        LocalDate expected = source.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
        LocalDate result = DateConversions.toLocalDate(source, converter);
        assertEquals(expected, result);
    }

    @Test
    void testFromSqlDate() {
        java.sql.Date source = java.sql.Date.valueOf("2023-05-10");
        LocalDate expected = source.toLocalDate();
        LocalDate result = DateConversions.toLocalDate(source, converter);
        assertEquals(expected, result);
    }

    @Test
    void testFromStringIsoDate() {
        String source = "2023-05-10";
        LocalDate expected = LocalDate.parse(source);
        LocalDate result = DateConversions.toLocalDate(source, converter);
        assertEquals(expected, result);
    }

    @Test
    void testFromNullReturnsNull() {
        assertNull(DateConversions.toLocalDate(null, converter));
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("successfulCases")
    void testSuccessfulConversion(Object from, LocalDate expected, String description, boolean useCustomConverter) {
        Converter conv = useCustomConverter ? customConverterReturning2000() : converter;
        LocalDate result = DateConversions.toLocalDate(from, conv);
        assertEquals(expected, result, description);
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("exceptionCases")
    void testExceptionConversion(Object from, Class<? extends Throwable> expectedException, String description, boolean useCustomConverter) {
        Converter conv = useCustomConverter ? customConverterThrowing() : converter;
        assertThrows(expectedException, () -> DateConversions.toLocalDate(from, conv), description);
    }
}