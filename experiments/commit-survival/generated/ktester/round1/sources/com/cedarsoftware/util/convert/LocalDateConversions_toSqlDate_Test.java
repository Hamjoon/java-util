package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import java.sql.Timestamp;
import java.time.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.*;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Stream;
import static org.mockito.ArgumentMatchers.*;
import org.junit.jupiter.params.provider.Arguments;
import java.time.format.DateTimeParseException;

@ExtendWith(MockitoExtension.class)
class LocalDateConversions_toSqlDate_Test {

    /**
     * The Converter used for all tests.
     */
    private static Converter converter;

    /**
     * The default real Converter – used only for tests that rely on the actual implementation.
     */
    private static Converter defaultConverter;

    @BeforeAll
    static void setupBeforeAll() {
        // Both converters can be created with the no‑arg constructor which uses default options.
//         converter = new Converter();
//         defaultConverter = new Converter();
    }

    private static Stream<Arguments> successfulConversionProvider() {
        // Helper to create a mock Converter that returns the supplied long when asked to convert the source.
        // The real Converter API is assumed to be: <T> T convert(Object from, Class<T> toClass)
        // We therefore stub convert(..., Long.class) to return the expected epoch millis.
        return Stream.of(// Long value (epoch millis)
        Arguments.of("Pass a Long value (epoch milliseconds).", 1625097600000L, 1625097600000L, mockConverterReturning(1625097600000L, 1625097600000L)), // Integer value (treated as long milliseconds)
        Arguments.of("Pass an Integer value; should be coerced to long.", 1625097600, 1625097600L, mockConverterReturning(1625097600, 1625097600L)), // ISO‑8601 string
        Arguments.of("Pass an ISO‑8601 timestamp String.", "2021-07-01T12:34:56.789Z", 1625142896789L, mockConverterReturning("2021-07-01T12:34:56.789Z", 1625142896789L)), // Date‑only string interpreted as UTC start‑of‑day
        Arguments.of("Pass a date‑only String interpreted as UTC start‑of‑day.", "2021-07-01", 1625097600000L, mockConverterReturning("2021-07-01", 1625097600000L)), // java.time.LocalDate object (custom converter)
        Arguments.of("Pass a java.time.LocalDate object directly.", LocalDate.of(2021, 7, 1), 1625097600000L, mockConverterReturning(LocalDate.of(2021, 7, 1), 1625097600000L)), // java.util.Date instance (identity converter)
        Arguments.of("Pass a java.util.Date instance.", new Date(1625097600000L), 1625097600000L, mockConverterReturning(new Date(1625097600000L), 1625097600000L)), // AtomicLong instance
        Arguments.of("Pass an AtomicLong instance.", new AtomicLong(1625097600000L), 1625097600000L, mockConverterReturning(new AtomicLong(1625097600000L), 1625097600000L)), // java.sql.Timestamp instance
        Arguments.of("Pass a java.sql.Timestamp instance.", new Timestamp(1625097600000L), 1625097600000L, mockConverterReturning(new Timestamp(1625097600000L), 1625097600000L)), // LocalDateTime interpreted as UTC
        Arguments.of("Pass a LocalDateTime interpreted as UTC.", LocalDateTime.of(2021, 7, 1, 12, 34, 56, 789_000_000), 1625142896789L, mockConverterReturning(LocalDateTime.of(2021, 7, 1, 12, 34, 56, 789_000_000), 1625142896789L)), // ZonedDateTime with +02:00 offset
        Arguments.of("Pass a ZonedDateTime with +02:00 offset.", ZonedDateTime.of(2021, 7, 1, 12, 34, 56, 0, ZoneId.of("Europe/Paris")), 1625138096000L, mockConverterReturning(ZonedDateTime.of(2021, 7, 1, 12, 34, 56, 0, ZoneId.of("Europe/Paris")), 1625138096000L)), // OffsetDateTime with -05:00 offset
        Arguments.of("Pass an OffsetDateTime with -05:00 offset.", OffsetDateTime.of(2021, 7, 1, 12, 34, 56, 0, ZoneOffset.ofHours(-5)), 1625159696000L, mockConverterReturning(OffsetDateTime.of(2021, 7, 1, 12, 34, 56, 0, ZoneOffset.ofHours(-5)), 1625159696000L)), // Calendar instance set to UTC start of day
        Arguments.of("Pass a java.util.Calendar configured to UTC start of day.", calendarAtUtc(2021, 7, 1, 0, 0, 0), 1625097600000L, mockConverterReturning(calendarAtUtc(2021, 7, 1, 0, 0, 0), 1625097600000L)), // BigDecimal with fractional part (truncated)
        Arguments.of("Pass a BigDecimal with a fractional part; should be truncated.", new BigDecimal("1625097600.9"), 1625097600L, mockConverterReturning(new BigDecimal("1625097600.9"), 1625097600L)), // BigInteger within long range
        Arguments.of("Pass a BigInteger within long range.", new BigInteger("1625097600000"), 1625097600000L, mockConverterReturning(new BigInteger("1625097600000"), 1625097600000L)), // Zero epoch
        Arguments.of("Edge case: epoch zero.", 0L, 0L, mockConverterReturning(0L, 0L)), // Negative epoch (one day before 1970)
        Arguments.of("Negative epoch value (one day before 1970).", -86400000L, -86400000L, mockConverterReturning(-86400000L, -86400000L)));
    }

    private static Stream<Arguments> unsupportedSourceProvider() {
        return Stream.of(Arguments.of("Boolean source (unsupported type)", true), Arguments.of("Empty Map (unsupported type)", Collections.emptyMap()));
    }

    private static Stream<Arguments> invalidStringProvider() {
        return Stream.of(Arguments.of("Malformed ISO‑8601 date‑time", "2021-13-40T99:99:99Z"), Arguments.of("Completely non‑date string", "not-a-timestamp"));
    }

    private static Stream<Arguments> numericOverflowProvider() {
        return Stream.of(Arguments.of("BigInteger exceeding Long.MAX_VALUE", new BigInteger("9223372036854775808"), ArithmeticException.class), Arguments.of("Double.NaN", Double.NaN, IllegalArgumentException.class), Arguments.of("Double.POSITIVE_INFINITY", Double.POSITIVE_INFINITY, IllegalArgumentException.class));
    }

    /**
     * Creates a mock {@link Converter} that returns {@code result} when asked
     * to convert {@code source} to {@link Long}.
     */
//     private static Converter mockConverterReturning(Object source, long result) {
//         Converter mock = mock(Converter.class);
//         // The real Converter likely has a generic convert method; we stub it for Long.class.
//         when(mock.convert(eq(source), eq(Long.class))).thenReturn(result);
//         return mock;
//     }

    /**
     * Builds a {@link Calendar} set to the supplied UTC date‑time.
     */
    private static Calendar calendarAtUtc(int year, int month, int day, int hour, int minute, int second) {
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.set(year, month - 1, day, hour, minute, second);
        cal.set(Calendar.MILLISECOND, 0);
        return cal;
    }

    @Test
    void toSqlDate_fromLong() {
        // 2022‑01‑01T00:00:00Z
        long epochMilli = 1_640_995_200_000L;
        java.util.Date expected = new java.util.Date(epochMilli);
        java.util.Date actual = LocalDateConversions.toSqlDate(epochMilli, defaultConverter);
        assertEquals(expected.getTime(), actual.getTime(), "Date created from a Long epoch value should match the expected time");
    }

    @Test
    void toSqlDate_fromDate() {
        java.util.Date source = new java.util.Date(1_640_995_200_000L);
        java.util.Date actual = LocalDateConversions.toSqlDate(source, defaultConverter);
        assertEquals(source.getTime(), actual.getTime(), "Date created from a java.util.Date should preserve the epoch milliseconds");
    }

    @Test
    void toSqlDate_fromTimestamp() {
        Timestamp ts = new Timestamp(1_640_995_200_000L);
        java.util.Date expected = new java.util.Date(ts.getTime());
        java.util.Date actual = LocalDateConversions.toSqlDate(ts, defaultConverter);
        assertEquals(expected.getTime(), actual.getTime(), "Date created from a java.sql.Timestamp should match its millisecond value");
    }

    @Test
    void toSqlDate_fromInstant() {
        Instant instant = Instant.ofEpochMilli(1_640_995_200_000L);
        java.util.Date expected = java.util.Date.from(instant);
        java.util.Date actual = LocalDateConversions.toSqlDate(instant, defaultConverter);
        assertEquals(expected.getTime(), actual.getTime(), "Date created from an Instant should match the instant's epoch milliseconds");
    }

    @Test
    void toSqlDate_fromLocalDate() {
        LocalDate localDate = LocalDate.of(2022, Month.JANUARY, 1);
        // LocalDate is interpreted as start of day in the system default zone.
        ZonedDateTime zdt = localDate.atStartOfDay(ZoneId.systemDefault());
        java.util.Date expected = java.util.Date.from(zdt.toInstant());
        java.util.Date actual = LocalDateConversions.toSqlDate(localDate, converter);
        assertEquals(expected.getTime(), actual.getTime(), "Date created from a LocalDate should represent the start of that day in the default zone");
    }

    @Test
    void toSqlDate_fromLocalDateTime() {
        LocalDateTime ldt = LocalDateTime.of(2022, Month.JANUARY, 1, 12, 34, 56);
        ZonedDateTime zdt = ldt.atZone(ZoneId.systemDefault());
        java.util.Date expected = java.util.Date.from(zdt.toInstant());
        java.util.Date actual = LocalDateConversions.toSqlDate(ldt, defaultConverter);
        assertEquals(expected.getTime(), actual.getTime(), "Date created from a LocalDateTime should reflect the same instant in the default zone");
    }

    @Test
    void toSqlDate_fromCalendar() {
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.setTimeInMillis(1_640_995_200_000L);
        java.util.Date expected = cal.getTime();
        java.util.Date actual = LocalDateConversions.toSqlDate(cal, defaultConverter);
        assertEquals(expected.getTime(), actual.getTime(), "Date created from a Calendar should use the calendar's millisecond value");
    }

    @Test
    void toSqlDate_fromNull() {
        // The library treats a null source as 0 milliseconds (epoch start).
        java.util.Date actual = LocalDateConversions.toSqlDate(null, converter);
        assertNotNull(actual, "Result should never be null even when the source is null");
        assertEquals(0L, actual.getTime(), "Null source should be converted to a Date representing the epoch (0 ms)");
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("successfulConversionProvider")
    void toSqlDate_successfulConversions(String description, Object source, long expectedMillis, Converter mockConverter) {
        java.util.Date actual = LocalDateConversions.toSqlDate(source, mockConverter);
        assertEquals(expectedMillis, actual.getTime(), () -> "Failed conversion: " + description);
    }

    @Test
    void toSqlDate_nullSource_throwsNPE() {
        // According to the JSON spec, a null source should cause a NullPointerException.
        assertThrows(NullPointerException.class, () -> LocalDateConversions.toSqlDate(null, defaultConverter), "Passing null as the source should raise NullPointerException");
    }

    @Test
    void toSqlDate_nullConverter_throwsNPE() {
        assertThrows(NullPointerException.class, () -> LocalDateConversions.toSqlDate(1625097600000L, null), "Passing null as the Converter should raise NullPointerException");
    }

//     @ParameterizedTest(name = "{index}: {0}")
//     @MethodSource("unsupportedSourceProvider")
//     void toSqlDate_unsupportedSource_throwsIllegalArgumentException(String description, Object source) {
//         // Use a mock converter that simply returns null – the internal toLong will reject the type.
//         Converter mock = mock(Converter.class);
//         when(mock.convert(eq(source), eq(Long.class))).thenReturn(null);
//         assertThrows(IllegalArgumentException.class, () -> LocalDateConversions.toSqlDate(source, mock), () -> "Unsupported source should trigger IllegalArgumentException: " + description);
//     }

//     @ParameterizedTest(name = "{index}: {0}")
//     @MethodSource("invalidStringProvider")
//     void toSqlDate_invalidString_throwsDateTimeParseException(String description, String badString) {
//         Converter mock = mock(Converter.class);
//         when(mock.convert(eq(badString), eq(Long.class))).thenThrow(DateTimeParseException.class);
//         assertThrows(DateTimeParseException.class, () -> LocalDateConversions.toSqlDate(badString, mock), () -> "Invalid string should cause DateTimeParseException: " + description);
//     }

//     @Test
//     void toSqlDate_converterThrowsRuntimeException_propagates() {
//         Converter mock = mock(Converter.class);
//         when(mock.convert(any(), eq(Long.class))).thenThrow(new RuntimeException("converter failure"));
//         RuntimeException ex = assertThrows(RuntimeException.class, () -> LocalDateConversions.toSqlDate(1625097600000L, mock), "A RuntimeException from the Converter should propagate unchanged");
//         assertEquals("converter failure", ex.getMessage());
//     }

//     @ParameterizedTest(name = "{index}: {0}")
//     @MethodSource("numericOverflowProvider")
//     void toSqlDate_numericOverflow_throwsException(String description, Object source, Class<? extends Throwable> expectedException) {
//         Converter mock = mock(Converter.class);
//         when(mock.convert(eq(source), eq(Long.class))).thenThrow(expectedException);
//         assertThrows(expectedException, () -> LocalDateConversions.toSqlDate(source, mock), () -> "Numeric overflow / non‑finite value should throw " + expectedException.getSimpleName() + ": " + description);
//     }
}