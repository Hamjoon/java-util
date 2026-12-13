package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.*;
import java.util.concurrent.atomic.AtomicLong;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import org.mockito.Mock;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.sql.Timestamp;
import java.util.*;
import java.util.stream.Stream;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LocalDateTimeConversions_toAtomicLong_Test {

    private Converter converter;

    @Mock
    Converter // Mockito will inject a mock instance
    mockConverter;

    static class MyNumber {

        final int value;

        MyNumber(int value) {
            this.value = value;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // The Converter requires a ConverterOptions instance; use the default options.
//         converter = new Converter(new ConverterOptions());
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC – not strictly required
        converter = null;
    }

    static Stream<Arguments> validNumericConversionsProvider() {
        return Stream.of(// primitive/wrapper numbers
        Arguments.of(123L, 123L), Arguments.of(45, 45L), // numeric strings (including whitespace)
        Arguments.of("6789", 6789L), Arguments.of("   42  ", 42L), // java.util.Date (epoch millis)
        Arguments.of(new Date(1_000L), 1_000L), // java.sql.Timestamp
        Arguments.of(new Timestamp(2_000L), 2_000L), // java.time.Instant
        Arguments.of(Instant.ofEpochMilli(3_000L), 3_000L), // java.util.Calendar (UTC)
        Arguments.of(calendarWithMillis(4_000L), 4_000L), // BigInteger
        Arguments.of(BigInteger.valueOf(1_234_567_890_123_456_789L), 1_234_567_890_123_456_789L), // BigDecimal (truncated)
        Arguments.of(new BigDecimal("9876.543"), 9_876L), // LocalDateTime interpreted as UTC
        Arguments.of(LocalDateTime.of(2020, 1, 2, 3, 4, 5), 1_577_922_245_000L));
    }

    private static Calendar calendarWithMillis(long millis) {
        Calendar cal = new GregorianCalendar(TimeZone.getTimeZone("UTC"));
        cal.setTimeInMillis(millis);
        return cal;
    }

    static Stream<Arguments> booleanConversionsProvider() {
        return Stream.of(Arguments.of(Boolean.TRUE, 1L), Arguments.of(Boolean.FALSE, 0L));
    }

    static Stream<Arguments> floatingPointConversionsProvider() {
        return Stream.of(Arguments.of((byte) 7, 7L), Arguments.of((short) -12, -12L), Arguments.of(12.34f, 12L), Arguments.of(56.78d, 56L));
    }

    static Stream<Arguments> temporalConversionsProvider() {
        return Stream.of(// LocalDate → start of day UTC
        Arguments.of(LocalDate.of(1970, 1, 2), 86_400_000L), // LocalTime → millis since midnight
        Arguments.of(LocalTime.of(12, 34, 56, 789_000_000), 45_296_789L), // ZonedDateTime with non‑UTC zone
        Arguments.of(ZonedDateTime.of(2021, 5, 15, 10, 20, 30, 0, ZoneId.of("Europe/Paris")), 1_621_070_430_000L), // OffsetDateTime with -05:00 offset
        Arguments.of(OffsetDateTime.of(2021, 5, 15, 10, 20, 30, 0, ZoneOffset.ofHours(-5)), 1_621_088_430_000L), // java.sql.Date (midnight UTC)
        Arguments.of(java.sql.Date.valueOf("2022-01-01"), 1_640_995_200_000L));
    }

    @Test
    void toAtomicLong_fromLong() {
        Long source = 123L;
        AtomicLong result = LocalDateTimeConversions.toAtomicLong(source, converter);
        assertNotNull(result);
        assertEquals(123L, result.get());
    }

    @Test
    void toAtomicLong_fromStringNumber() {
        String source = "456";
        AtomicLong result = LocalDateTimeConversions.toAtomicLong(source, converter);
        assertNotNull(result);
        assertEquals(456L, result.get());
    }

    @Test
    void toAtomicLong_fromDate() {
        // Date representing epoch + 1_000 milliseconds
        Date source = new Date(1_000L);
        AtomicLong result = LocalDateTimeConversions.toAtomicLong(source, converter);
        assertNotNull(result);
        assertEquals(1_000L, result.get());
    }

    @Test
    void toAtomicLong_fromCalendar() {
        Calendar cal = new GregorianCalendar(TimeZone.getTimeZone("UTC"));
        cal.setTimeInMillis(2_500L);
        AtomicLong result = LocalDateTimeConversions.toAtomicLong(cal, converter);
        assertNotNull(result);
        assertEquals(2_500L, result.get());
    }

    @Test
    void toAtomicLong_fromLocalDateTime() {
        // 2023‑03‑15T12:30:45.123 (UTC) -> epoch millis
        LocalDateTime ldt = LocalDateTime.of(2023, Month.MARCH, 15, 12, 30, 45, 123_000_000);
        ZonedDateTime zdt = ldt.atZone(ZoneOffset.UTC);
        long expected = zdt.toInstant().toEpochMilli();
        AtomicLong result = LocalDateTimeConversions.toAtomicLong(ldt, converter);
        assertNotNull(result);
        assertEquals(expected, result.get());
    }

    @Test
    void toAtomicLong_fromNull() {
        AtomicLong result = LocalDateTimeConversions.toAtomicLong(null, converter);
        assertNotNull(result);
        // Converter returns 0 for null numeric conversion
        assertEquals(0L, result.get());
    }

    @Test
    void toAtomicLong_fromBigDecimal() {
        AtomicLong result = LocalDateTimeConversions.toAtomicLong(new java.math.BigDecimal("789.99"), converter);
        assertNotNull(result);
        // Conversion truncates toward zero (as long)
        assertEquals(789L, result.get());
    }

    @Test
    void toAtomicLong_fromInstant() {
        Instant instant = Instant.ofEpochMilli(9_876L);
        AtomicLong result = LocalDateTimeConversions.toAtomicLong(instant, converter);
        assertNotNull(result);
        assertEquals(9_876L, result.get());
    }

    @ParameterizedTest(name = "toAtomicLong({0}) → {1}")
    @MethodSource("validNumericConversionsProvider")
    void toAtomicLong_validNumericConversions(Object from, long expected) {
        AtomicLong result = LocalDateTimeConversions.toAtomicLong(from, converter);
        assertNotNull(result);
        assertEquals(expected, result.get());
    }

    @Test
    void toAtomicLong_nullSource_throwsNPE() {
        assertThrows(NullPointerException.class, () -> LocalDateTimeConversions.toAtomicLong(null, converter));
    }

    @ParameterizedTest(name = "toAtomicLong({0}) → {1}")
    @MethodSource("booleanConversionsProvider")
    void toAtomicLong_booleanConversions(Boolean from, long expected) {
        AtomicLong result = LocalDateTimeConversions.toAtomicLong(from, converter);
        assertNotNull(result);
        assertEquals(expected, result.get());
    }

    @ParameterizedTest(name = "toAtomicLong({0}) → {1}")
    @MethodSource("floatingPointConversionsProvider")
    void toAtomicLong_floatingPointConversions(Object from, long expected) {
        AtomicLong result = LocalDateTimeConversions.toAtomicLong(from, converter);
        assertNotNull(result);
        assertEquals(expected, result.get());
    }

    @ParameterizedTest(name = "toAtomicLong(\"{0}\") throws NumberFormatException")
    @ValueSource(strings = { "", "   ", "abc123", "0xFF" })
    void toAtomicLong_invalidStringInputs(String source) {
        assertThrows(NumberFormatException.class, () -> LocalDateTimeConversions.toAtomicLong(source, converter));
    }

    @ParameterizedTest(name = "toAtomicLong(\"{0}\") → {1}")
    @CsvSource({ "'+123',123", "'00123',123" })
    void toAtomicLong_validStringWithSignOrLeadingZeros(String source, long expected) {
        AtomicLong result = LocalDateTimeConversions.toAtomicLong(source, converter);
        assertNotNull(result);
        assertEquals(expected, result.get());
    }

    @Test
    void toAtomicLong_bigDecimalOverflow_throwsArithmeticException() {
        BigDecimal overflow = BigDecimal.valueOf(Long.MAX_VALUE).add(BigDecimal.ONE);
        assertThrows(ArithmeticException.class, () -> LocalDateTimeConversions.toAtomicLong(overflow, converter));
    }

    @Test
    void toAtomicLong_bigIntegerUnderflow_throwsArithmeticException() {
        BigInteger underflow = BigInteger.valueOf(Long.MIN_VALUE).subtract(BigInteger.ONE);
        assertThrows(ArithmeticException.class, () -> LocalDateTimeConversions.toAtomicLong(underflow, converter));
    }

    @ParameterizedTest(name = "toAtomicLong({0}) → {1}")
    @MethodSource("temporalConversionsProvider")
    void toAtomicLong_temporalConversions(Object from, long expected) {
        AtomicLong result = LocalDateTimeConversions.toAtomicLong(from, converter);
        assertNotNull(result);
        assertEquals(expected, result.get());
    }

    @Test
    void toAtomicLong_customConverterDelegates() {
        MyNumber src = new MyNumber(555);
        // Simulate a converter that knows how to turn MyNumber into a Long
        when(mockConverter.convert(eq(src), eq(Long.class))).thenReturn(555L);
        AtomicLong result = LocalDateTimeConversions.toAtomicLong(src, mockConverter);
        assertNotNull(result);
        assertEquals(555L, result.get());
        verify(mockConverter).convert(eq(src), eq(Long.class));
    }

    @Test
    void toAtomicLong_unsupportedSource_throwsIllegalArgumentException() {
        Object unsupported = new Object();
        assertThrows(IllegalArgumentException.class, () -> LocalDateTimeConversions.toAtomicLong(unsupported, converter));
    }

    @Test
    void toAtomicLong_converterThrowsRuntimeException_propagates() {
        MyNumber src = new MyNumber(555);
        when(mockConverter.convert(eq(src), eq(Long.class))).thenThrow(new RuntimeException("converter failure"));
        RuntimeException ex = assertThrows(RuntimeException.class, () -> LocalDateTimeConversions.toAtomicLong(src, mockConverter));
        assertEquals("converter failure", ex.getMessage());
    }

    @Test
    void toAtomicLong_converterReturnsNull_throwsNullPointerException() {
        MyNumber src = new MyNumber(555);
        when(mockConverter.convert(eq(src), eq(Long.class))).thenReturn(null);
        assertThrows(NullPointerException.class, () -> LocalDateTimeConversions.toAtomicLong(src, mockConverter));
    }

    @ParameterizedTest(name = "toAtomicLong(\"{0}\") throws NumberFormatException")
    @ValueSource(strings = { "9223372036854775808", "-9223372036854775809" })
    void toAtomicLong_numericStringOverflow(String source) {
        assertThrows(NumberFormatException.class, () -> LocalDateTimeConversions.toAtomicLong(source, converter));
    }
}