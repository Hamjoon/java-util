package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.*;
import java.sql.Timestamp;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.time.format.DateTimeParseException;
import java.util.*;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.concurrent.atomic.AtomicLong;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class LocalDateTimeConversions_toLong_Test {

    /**
     * The {@link Converter} instance used for all test cases.
     */
    private Converter converter;

    /**
     * The default {@link Converter} used for most test cases.
     */
    private Converter defaultConverter;

    /**
     * Minimal custom class used only for the custom‑converter test.
     */
    private static final class MyCustomDate {
        // No fields needed – the class merely exists to be recognised by the mock.
    }

    @BeforeEach
    void setupBeforeEach() {
        // The Converter class now requires a ConverterOptions instance.
//         converter = new Converter(new ConverterOptions());
//         defaultConverter = new Converter(new ConverterOptions());
    }

    /**
     * Supplies the successful conversion test data.
     */
    private static List<Arguments> successfulConversionProvider() {
        // 2021‑01‑01T00:00:00Z
        long epoch = 1_609_459_200_000L;
        Calendar utcCal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        utcCal.setTimeInMillis(epoch);
        return List.of(// Instant
        Arguments.of(Instant.ofEpochMilli(epoch), epoch), // Number types
        Arguments.of(Long.valueOf(epoch), epoch), Arguments.of(Integer.valueOf((int) epoch), epoch), Arguments.of(Double.valueOf((double) epoch), epoch), // java.util.Date
        Arguments.of(new Date(epoch), epoch), // java.sql.Timestamp
        Arguments.of(new Timestamp(epoch), epoch), // Calendar (UTC)
        Arguments.of(utcCal, epoch), // LocalDateTime (interpreted as UTC)
        Arguments.of(LocalDateTime.of(2021, 1, 1, 0, 0), epoch), // LocalDate (start of day UTC)
        Arguments.of(LocalDate.of(2021, 1, 1), epoch), // ZonedDateTime (America/New_York, UTC‑5 → +5 h)
        Arguments.of(ZonedDateTime.of(2021, 1, 1, 0, 0, 0, 0, ZoneId.of("America/New_York")), epoch + 5 * 60 * 60 * 1000), // OffsetDateTime (+02:00 → –2 h)
        Arguments.of(OffsetDateTime.of(2021, 1, 1, 0, 0, 0, 0, ZoneOffset.ofHours(2)), epoch - 2 * 60 * 60 * 1000), // ISO‑8601 string (UTC)
        Arguments.of("2021-01-01T00:00:00Z", epoch), // ISO‑8601 string with positive offset
        Arguments.of("2021-01-01T00:00:00+02:00", epoch - 2 * 60 * 60 * 1000), // Custom formatted string – the library recognises “yyyy/MM/dd HH:mm:ss”
        Arguments.of("2021/01/01 00:00:00", epoch), // BigDecimal
        Arguments.of(new BigDecimal("1609459200000"), epoch), // BigInteger
        Arguments.of(new BigInteger("1609459200000"), epoch), // AtomicLong
        Arguments.of(new AtomicLong(epoch), epoch));
    }

    /**
     * Supplies the exception‑expecting test data.
     */
    private static List<Arguments> exceptionConversionProvider() {
        return List.of(// Null source
        Arguments.of(null, NullPointerException.class), // Unsupported Boolean
        Arguments.of(Boolean.TRUE, IllegalArgumentException.class), // Empty string
        Arguments.of("", IllegalArgumentException.class), // Unparseable character string
        Arguments.of('A', IllegalArgumentException.class), // Invalid ISO‑8601 date (Feb 30)
        Arguments.of("2021-02-30T00:00:00Z", DateTimeParseException.class), // BigDecimal overflow (greater than Long.MAX_VALUE)
        Arguments.of(new BigDecimal("9223372036854775808"), ArithmeticException.class), // Double.NaN
        Arguments.of(Double.NaN, IllegalArgumentException.class), // LocalTime (no date component)
        Arguments.of(LocalTime.of(12, 34), IllegalArgumentException.class), // List (unsupported collection)
        Arguments.of(new ArrayList<>(), IllegalArgumentException.class), // Map (unsupported collection)
        Arguments.of(new HashMap<>(), IllegalArgumentException.class), // Plain Object (no custom converter supplied)
        Arguments.of(new Object(), IllegalArgumentException.class));
    }

    /**
     * Simple description helper for assertion messages – avoids {@code null}
     * pointer issues and gives readable output for collections.
     */
    private static String describe(Object obj) {
        if (obj == null)
            return "null";
        if (obj instanceof String)
            return "\"" + obj + "\"";
        return obj.getClass().getSimpleName() + "@" + Integer.toHexString(System.identityHashCode(obj));
    }

    @Test
    void toLong_givenJavaUtilDate_returnsSameEpochMilli() {
        // GIVEN
        long now = System.currentTimeMillis();
        Date date = new Date(now);
        // WHEN
        long result = LocalDateTimeConversions.toLong(date, converter);
        // THEN
        assertEquals(now, result, "toLong(Date) should return the same epoch milli as Date#getTime()");
    }

    @Test
    void toLong_givenInstant_returnsSameEpochMilli() {
        // GIVEN
        Instant instant = Instant.now();
        // WHEN
        long result = LocalDateTimeConversions.toLong(instant, converter);
        // THEN
        assertEquals(instant.toEpochMilli(), result, "toLong(Instant) should return the instant's epoch milli");
    }

    @Test
    void toLong_givenTimestamp_returnsSameEpochMilli() {
        // GIVEN
        long now = System.currentTimeMillis();
        Timestamp timestamp = new Timestamp(now);
        // WHEN
        long result = LocalDateTimeConversions.toLong(timestamp, converter);
        // THEN
        assertEquals(now, result, "toLong(Timestamp) should return the same epoch milli as Timestamp#getTime()");
    }

    @Test
    void toLong_givenLocalDateTime_returnsEpochMilliUsingUTC() {
        // GIVEN
        LocalDateTime ldt = LocalDateTime.of(2023, Month.MARCH, 15, 12, 30, 45, 123_000_000);
        Instant expected = ldt.toInstant(ZoneOffset.UTC);
        // WHEN
        long result = LocalDateTimeConversions.toLong(ldt, converter);
        // THEN
        assertEquals(expected.toEpochMilli(), result, "toLong(LocalDateTime) should interpret the value as UTC and return the correct epoch milli");
    }

    @Test
    void toLong_givenZonedDateTime_returnsSameEpochMilli() {
        // GIVEN
        ZonedDateTime zdt = ZonedDateTime.of(2022, 12, 31, 23, 59, 59, 0, ZoneId.of("America/New_York"));
        Instant expected = zdt.toInstant();
        // WHEN
        long result = LocalDateTimeConversions.toLong(zdt, converter);
        // THEN
        assertEquals(expected.toEpochMilli(), result, "toLong(ZonedDateTime) should return the epoch milli of the underlying Instant");
    }

    @Test
    void toLong_givenOffsetDateTime_returnsSameEpochMilli() {
        // GIVEN
        OffsetDateTime odt = OffsetDateTime.of(2021, 6, 10, 8, 15, 30, 0, ZoneOffset.ofHoursMinutes(-5, 0));
        Instant expected = odt.toInstant();
        // WHEN
        long result = LocalDateTimeConversions.toLong(odt, converter);
        // THEN
        assertEquals(expected.toEpochMilli(), result, "toLong(OffsetDateTime) should return the epoch milli of the underlying Instant");
    }

    @Test
    void toLong_givenLongNumber_returnsSameValue() {
        // GIVEN
        Long value = 1_642_345_678_901L;
        // WHEN
        long result = LocalDateTimeConversions.toLong(value, converter);
        // THEN
        assertEquals(value.longValue(), result, "toLong(Long) should treat the number as epoch milli directly");
    }

    @Test
    void toLong_givenStringRepresentingNumber_returnsParsedEpochMilli() {
        // GIVEN
        String epochString = "1678901234567";
        // WHEN
        long result = LocalDateTimeConversions.toLong(epochString, converter);
        // THEN
        assertEquals(Long.parseLong(epochString), result, "toLong(String) should parse the string as a long epoch milli value");
    }

    @Test
    void toLong_givenUnsupportedType_throwsException() {
        // GIVEN
        Object unsupported = new Object();
        // WHEN / THEN
        assertThrows(RuntimeException.class, () -> LocalDateTimeConversions.toLong(unsupported, converter), "Conversion of an unsupported type should result in a RuntimeException (as per library contract)");
    }

    /**
     * All source objects that should be converted successfully to a long
     * representing epoch‑milliseconds.
     */
    @ParameterizedTest(name = "[{index}] toLong({0}) → {1}")
    @MethodSource("successfulConversionProvider")
    void toLong_successfulConversions(Object from, long expected) {
        long result = LocalDateTimeConversions.toLong(from, defaultConverter);
        assertEquals(expected, result, () -> "Expected toLong(" + describe(from) + ") to be " + expected);
    }

    /**
     * All source objects that should cause {@code toLong} to throw an exception.
     */
    @ParameterizedTest(name = "[{index}] toLong({0}) throws {1}")
    @MethodSource("exceptionConversionProvider")
    void toLong_exceptionConversions(Object from, Class<? extends Throwable> expectedException) {
        assertThrows(expectedException, () -> LocalDateTimeConversions.toLong(from, defaultConverter), () -> "Expected toLong(" + describe(from) + ") to throw " + expectedException.getSimpleName());
    }

    /**
     * When the source type is not natively supported, the supplied {@link Converter}
     * should be consulted.  This test verifies that behaviour by mocking a
     * {@link Converter} that knows how to turn {@link MyCustomDate} into an
     * {@link Instant}.
     */
    @Test
    void toLong_customConverter_isInvoked() {
        // GIVEN – a source type that the library does not handle directly
        MyCustomDate custom = new MyCustomDate();
        // AND – a mock Converter that returns a known Instant for this type
        Converter mockConverter = mock(Converter.class);
        when(mockConverter.convert(eq(custom), eq(Instant.class))).thenReturn(Instant.ofEpochMilli(123_456_789L));
        // WHEN
        long result = LocalDateTimeConversions.toLong(custom, mockConverter);
        // THEN
        assertEquals(123_456_789L, result, "Custom converter should be used and its Instant value returned");
        // Verify that the mock was indeed called.
        verify(mockConverter, times(1)).convert(eq(custom), eq(Instant.class));
    }
}