package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.sql.Timestamp;
import java.time.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.stubbing.Answer;
import org.mockito.invocation.InvocationOnMock;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.*;
import java.util.concurrent.atomic.*;
import static org.mockito.ArgumentMatchers.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class NumberConversions_toTimestamp_Test {

    /**
     * Shared Converter instance used by all tests.
     */
    private static Converter converter;

    /**
     * Shared real Converter used for the majority of tests.
     */
    private static Converter realConverter;

    @BeforeAll
    static void setupBeforeAll() {
        // Use the default Converter constructor; this creates a Converter with default settings.
//         converter = new Converter();
//         realConverter = new Converter();
    }

    @AfterAll
    static void teardownAfterAll() {
        // Release the static reference – not strictly necessary but keeps the test tidy.
        converter = null;
        realConverter = null;
    }

    private static Stream<Arguments> provideInvalidInputs() {
        return Stream.of(Arguments.of("null source should cause NPE", null, NullPointerException.class), Arguments.of("unsupported Object type", new Object(), IllegalArgumentException.class), Arguments.of("non‑numeric String", "notANumber", IllegalArgumentException.class), Arguments.of("empty String", "", IllegalArgumentException.class), Arguments.of("whitespace String", "   ", IllegalArgumentException.class), Arguments.of("BigDecimal overflow", new BigDecimal("9223372036854775808"), IllegalArgumentException.class), Arguments.of("BigInteger overflow", new BigInteger("9223372036854775808"), IllegalArgumentException.class), Arguments.of("NaN double", Double.NaN, IllegalArgumentException.class), Arguments.of("Positive infinity double", Double.POSITIVE_INFINITY, IllegalArgumentException.class), Arguments.of("Negative infinity float", Float.NEGATIVE_INFINITY, IllegalArgumentException.class), Arguments.of("LocalTime unsupported", LocalTime.of(12, 34, 56), IllegalArgumentException.class), Arguments.of("YearMonth unsupported", YearMonth.of(2023, 5), IllegalArgumentException.class), Arguments.of("Boolean unsupported", true, IllegalArgumentException.class), Arguments.of("Year unsupported", Year.of(1999), IllegalArgumentException.class));
    }

    @Test
    void shouldConvertLongToTimestamp() {
        // arbitrary epoch milliseconds
        long epochMilli = 1_642_000_123_456L;
        Timestamp expected = new Timestamp(epochMilli);
        Timestamp actual = NumberConversions.toTimestamp(epochMilli, converter);
        assertEquals(expected, actual, "Timestamp created from a long value should match expected");
    }

    @Test
    void shouldConvertStringToTimestamp() {
        // same value as above, but as a string
        String epochString = "1642000123456";
        Timestamp expected = new Timestamp(Long.parseLong(epochString));
        Timestamp actual = NumberConversions.toTimestamp(epochString, converter);
        assertEquals(expected, actual, "Timestamp created from a numeric String should match expected");
    }

    @Test
    void shouldConvertDateToTimestamp() {
        Date date = new Date(1_642_000_123_456L);
        Timestamp expected = new Timestamp(date.getTime());
        Timestamp actual = NumberConversions.toTimestamp(date, converter);
        assertEquals(expected, actual, "Timestamp created from java.util.Date should match expected");
    }

    @Test
    void shouldConvertLocalDateTimeToTimestamp() {
        // LocalDateTime is interpreted as the system default zone when converting to epoch millis.
        LocalDateTime ldt = LocalDateTime.ofInstant(Instant.ofEpochMilli(1_642_000_123_456L), ZoneId.systemDefault());
        Timestamp expected = Timestamp.valueOf(ldt);
        Timestamp actual = NumberConversions.toTimestamp(ldt, converter);
        assertEquals(expected, actual, "Timestamp created from LocalDateTime should match expected");
    }

    @Test
    void shouldConvertInstantToTimestamp() {
        Instant instant = Instant.ofEpochMilli(1_642_000_123_456L);
        Timestamp expected = Timestamp.from(instant);
        Timestamp actual = NumberConversions.toTimestamp(instant, converter);
        assertEquals(expected, actual, "Timestamp created from Instant should match expected");
    }

    @Test
    void shouldConvertZonedDateTimeToTimestamp() {
        ZonedDateTime zdt = ZonedDateTime.ofInstant(Instant.ofEpochMilli(1_642_000_123_456L), ZoneId.of("UTC"));
        Timestamp expected = Timestamp.from(zdt.toInstant());
        Timestamp actual = NumberConversions.toTimestamp(zdt, converter);
        assertEquals(expected, actual, "Timestamp created from ZonedDateTime should match expected");
    }

    @Test
    void shouldConvertOffsetDateTimeToTimestamp() {
        OffsetDateTime odt = OffsetDateTime.ofInstant(Instant.ofEpochMilli(1_642_000_123_456L), ZoneOffset.UTC);
        Timestamp expected = Timestamp.from(odt.toInstant());
        Timestamp actual = NumberConversions.toTimestamp(odt, converter);
        assertEquals(expected, actual, "Timestamp created from OffsetDateTime should match expected");
    }

    @Test
    void shouldConvertNullToTimestampZero() {
        // The conversion chain ultimately falls back to 0 for null values when converting to a primitive long.
        Timestamp expected = new Timestamp(0L);
        Timestamp actual = NumberConversions.toTimestamp(null, converter);
        assertEquals(expected, actual, "Null input should result in a Timestamp representing epoch 0");
    }

    @Test
    void shouldConvertIntegerToTimestamp() {
        int value = 42;
        Timestamp expected = new Timestamp(value);
        Timestamp actual = NumberConversions.toTimestamp(value, realConverter);
        assertEquals(expected, actual);
    }

    @Test
    void shouldConvertNumericStringToTimestamp() {
        String epochString = "1642000123456";
        Timestamp expected = new Timestamp(Long.parseLong(epochString));
        Timestamp actual = NumberConversions.toTimestamp(epochString, realConverter);
        assertEquals(expected, actual);
    }

    @Test
    void shouldReturnSameTimestampWhenInputIsTimestamp() {
        Timestamp ts = Timestamp.valueOf("2022-12-31 23:59:59.123");
        Timestamp actual = NumberConversions.toTimestamp(ts, realConverter);
        assertEquals(ts, actual);
    }

    @Test
    void shouldConvertCalendarToTimestamp() {
        Calendar calendar = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        calendar.set(2021, Calendar.MARCH, 15, 10, 20, 30);
        calendar.set(Calendar.MILLISECOND, 400);
        Timestamp expected = new Timestamp(calendar.getTimeInMillis());
        Timestamp actual = NumberConversions.toTimestamp(calendar, realConverter);
        assertEquals(expected, actual);
    }

    @Test
    void shouldConvertSqlDateToTimestamp() {
        // 2021-06-01 00:00:00 UTC
        java.sql.Date sqlDate = new java.sql.Date(1_622_505_600_000L);
        Timestamp expected = new Timestamp(sqlDate.getTime());
        Timestamp actual = NumberConversions.toTimestamp(sqlDate, realConverter);
        assertEquals(expected, actual);
    }

    @Test
    void shouldConvertLocalDateToTimestamp() {
        LocalDate ld = LocalDate.of(2022, 12, 31);
        // start‑of‑day in the system default zone
        ZonedDateTime zdt = ld.atStartOfDay(ZoneId.systemDefault());
        Timestamp expected = Timestamp.from(zdt.toInstant());
        Timestamp actual = NumberConversions.toTimestamp(ld, realConverter);
        assertEquals(expected, actual);
    }

    @Test
    void shouldConvertBigDecimalToTimestamp() {
        BigDecimal bd = new BigDecimal("12345.678");
        // longValue truncates the fraction
        Timestamp expected = new Timestamp(12345L);
        Timestamp actual = NumberConversions.toTimestamp(bd, realConverter);
        assertEquals(expected, actual);
    }

    @Test
    void shouldConvertBigIntegerToTimestamp() {
        BigInteger bi = new BigInteger(Long.toString(Long.MAX_VALUE));
        Timestamp expected = new Timestamp(Long.MAX_VALUE);
        Timestamp actual = NumberConversions.toTimestamp(bi, realConverter);
        assertEquals(expected, actual);
    }

    @Test
    void shouldConvertAtomicLongToTimestamp() {
        AtomicLong al = new AtomicLong(5_000L);
        Timestamp expected = new Timestamp(5_000L);
        Timestamp actual = NumberConversions.toTimestamp(al, realConverter);
        assertEquals(expected, actual);
    }

    @Test
    void shouldConvertAtomicIntegerToTimestamp() {
        AtomicInteger ai = new AtomicInteger(-1_000);
        Timestamp expected = new Timestamp(-1_000L);
        Timestamp actual = NumberConversions.toTimestamp(ai, realConverter);
        assertEquals(expected, actual);
    }

    @Test
    void shouldConvertLongMaxValueToTimestamp() {
        Timestamp expected = new Timestamp(Long.MAX_VALUE);
        Timestamp actual = NumberConversions.toTimestamp(Long.MAX_VALUE, realConverter);
        assertEquals(expected, actual);
    }

    @Test
    void shouldConvertLongMinValueToTimestamp() {
        Timestamp expected = new Timestamp(Long.MIN_VALUE);
        Timestamp actual = NumberConversions.toTimestamp(Long.MIN_VALUE, realConverter);
        assertEquals(expected, actual);
    }

    @Test
    void shouldUseCustomConverterThatDoublesValue() {
        // Custom converter: doubles any numeric input before the long conversion.
        Converter mockConverter = Mockito.mock(Converter.class);
        Answer<Object> doubler = invocation -> {
            Object arg = invocation.getArgument(0);
            if (arg instanceof Number) {
                return ((Number) arg).longValue() * 2;
            }
            return null;
        };
        Mockito.when(mockConverter.convert(any(), eq(Long.class))).thenAnswer(doubler);
        String input = "1000";
        // Expected: 1000 -> 1000L (original) -> doubled to 2000L -> Timestamp(2000)
        Timestamp expected = new Timestamp(2_000L);
        Timestamp actual = NumberConversions.toTimestamp(input, mockConverter);
        assertEquals(expected, actual);
    }

    @Test
    void shouldPropagateNullFromCustomConverterAsNPE() {
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(any(), eq(Long.class))).thenReturn(null);
        String input = "12345";
        assertThrows(NullPointerException.class, () -> NumberConversions.toTimestamp(input, mockConverter));
    }

    @Test
    void shouldPropagateRuntimeExceptionFromCustomConverter() {
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(any(), eq(Long.class))).thenThrow(new RuntimeException("boom"));
        String input = "67890";
        RuntimeException ex = assertThrows(RuntimeException.class, () -> NumberConversions.toTimestamp(input, mockConverter));
        assertEquals("boom", ex.getMessage());
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("provideInvalidInputs")
    void shouldThrowExpectedException(String description, Object from, Class<? extends Throwable> expected) {
        assertThrows(expected, () -> NumberConversions.toTimestamp(from, realConverter), description);
    }

    @Test
    void shouldThrowIllegalArgumentWhenConverterReturnsUnsupportedObject() {
        Converter mockConverter = Mockito.mock(Converter.class);
        // Return a value that cannot be cast to Long – we cheat the generic type via a cast.
        Mockito.when(mockConverter.convert(any(), eq(Long.class))).thenAnswer(invocation -> (Long) (Object) new Object());
        String input = "12345";
        assertThrows(IllegalArgumentException.class, () -> NumberConversions.toTimestamp(input, mockConverter));
    }

    @Test
    void shouldThrowIllegalArgumentWhenConverterReturnsNonNumericString() {
        Converter mockConverter = Mockito.mock(Converter.class);
        // Return a String that is not a numeric representation, again casting to Long to satisfy the generic signature.
        Mockito.when(mockConverter.convert(any(), eq(Long.class))).thenAnswer(invocation -> (Long) (Object) "notANumber");
        String input = "12345";
        assertThrows(IllegalArgumentException.class, () -> NumberConversions.toTimestamp(input, mockConverter));
    }
}