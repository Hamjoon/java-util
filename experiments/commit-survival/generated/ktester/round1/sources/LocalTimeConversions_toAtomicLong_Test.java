package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.concurrent.atomic.AtomicLong;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.time.LocalTime;
import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.TimeZone;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class LocalTimeConversions_toAtomicLong_Test {

    @Mock
    private Converter // mocked dependency
    mockConverter;

    /**
     * Simple POJO used in custom‑converter tests.
     */
    static final class MyNumber {

        private final long value;

        MyNumber(long v) {
            this.value = v;
        }

        long getValue() {
            return value;
        }
    }

    /**
     * Minimal exception class used by the tests when the real
     * {@code ConversionException} is not available on the class‑path.
     */
    public static class ConversionException extends RuntimeException {

        public ConversionException(String message) {
            super(message);
        }
    }

    @AfterEach
    void teardownAfterEach() {
        // Verify that no unexpected interactions occurred.
        verifyNoMoreInteractions(mockConverter);
    }

    private static Stream<Arguments> validNumericConversions() {
        return Stream.of(Arguments.of("Long object", 123L, 123L), Arguments.of("Integer (autoboxed)", 456, 456L), Arguments.of("Double – truncates fractional part", 78.9, 78L), Arguments.of("String numeric", "9876543210", 9_876_543_210L), Arguments.of("String with whitespace and negative sign", "   -42   ", -42L), Arguments.of("String with explicit plus sign", "+42", 42L), Arguments.of("String with leading zeros", "00000123", 123L), Arguments.of("AtomicLong source – unwrap & re‑wrap", new AtomicLong(5555L), 5555L), Arguments.of("AtomicInteger source – convert int value", new AtomicInteger(777), 777L), Arguments.of("BigDecimal with fraction – truncate", new BigDecimal("1234567890123.987"), 1_234_567_890_123L), Arguments.of("BigDecimal equal to Long.MIN_VALUE", new BigDecimal("-9223372036854775808"), Long.MIN_VALUE), Arguments.of("BigInteger equal to Long.MAX_VALUE", new BigInteger("9223372036854775807"), Long.MAX_VALUE));
    }

    private static Stream<Arguments> validTemporalConversions() {
        // LocalTime → nanoseconds since start of day
        LocalTime lt = LocalTime.of(12, 34, 56, 123_456_789);
        // 12*3600+34*60+56 = 45296 seconds → *1_000_000_000 + 123_456_789
        long nanos = lt.toNanoOfDay();
        // Calendar → epoch milliseconds (UTC)
        Calendar cal = new GregorianCalendar(TimeZone.getTimeZone("UTC"));
        cal.clear();
        cal.set(2023, Calendar.JANUARY, 1, 10, 20, 30);
        long epochMillis = cal.getTimeInMillis();
        return Stream.of(Arguments.of("LocalTime → nanoseconds", lt, nanos), Arguments.of("Calendar → epoch millis", cal, epochMillis));
    }

    private static Stream<Arguments> invalidConversions() {
        return Stream.of(Arguments.of("Null source without converter", null, NullPointerException.class), Arguments.of("Unsupported type (plain Object)", new Object(), IllegalArgumentException.class), Arguments.of("Boolean value – not supported", Boolean.TRUE, IllegalArgumentException.class), Arguments.of("Scientific notation string – unsupported", "9.999E2", IllegalArgumentException.class), Arguments.of("String containing only whitespace", "   ", IllegalArgumentException.class), Arguments.of("Empty string", "", IllegalArgumentException.class), Arguments.of("BigInteger overflow (greater than Long.MAX_VALUE)", new BigInteger("12345678901234567890"), IllegalArgumentException.class), Arguments.of("Long overflow via string", "9223372036854775808", IllegalArgumentException.class), Arguments.of("Long overflow via arithmetic expression (Long.MAX_VALUE + 1)", Long.MAX_VALUE + 1L, IllegalArgumentException.class));
    }

    @Test
    void toAtomicLong_givenLongNumber_returnsCorrespondingAtomicLong() {
        // GIVEN
        Long source = 42L;
        when(mockConverter.convert(source, Long.class)).thenReturn(42L);
        // WHEN
        AtomicLong result = LocalTimeConversions.toAtomicLong(source, mockConverter);
        // THEN
        assertNotNull(result, "Resulting AtomicLong should not be null");
        assertEquals(42L, result.get(), "AtomicLong should contain the converted long value");
        verify(mockConverter).convert(source, Long.class);
    }

    @Test
    void toAtomicLong_givenStringNumber_returnsCorrespondingAtomicLong() {
        // GIVEN
        String source = "12345";
        when(mockConverter.convert(source, Long.class)).thenReturn(12345L);
        // WHEN
        AtomicLong result = LocalTimeConversions.toAtomicLong(source, mockConverter);
        // THEN
        assertNotNull(result);
        assertEquals(12345L, result.get());
        verify(mockConverter).convert(source, Long.class);
    }

    @Test
    void toAtomicLong_givenNull_returnsZeroAtomicLong() {
        // GIVEN
        when(mockConverter.convert(null, Long.class)).thenReturn(0L);
        // WHEN
        AtomicLong result = LocalTimeConversions.toAtomicLong(null, mockConverter);
        // THEN
        assertNotNull(result);
        assertEquals(0L, result.get());
        verify(mockConverter).convert(null, Long.class);
    }

    @Test
    void toAtomicLong_givenLongNumber_delegatesToConverter() {
        Long source = 123L;
        when(mockConverter.convert(source, Long.class)).thenReturn(123L);
        AtomicLong result = LocalTimeConversions.toAtomicLong(source, mockConverter);
        assertNotNull(result);
        assertEquals(123L, result.get());
        verify(mockConverter).convert(source, Long.class);
    }

    @Test
    void toAtomicLong_givenStringNumber_delegatesToConverter() {
        String source = "456";
        when(mockConverter.convert(source, Long.class)).thenReturn(456L);
        AtomicLong result = LocalTimeConversions.toAtomicLong(source, mockConverter);
        assertNotNull(result);
        assertEquals(456L, result.get());
        verify(mockConverter).convert(source, Long.class);
    }

    @Test
    void toAtomicLong_givenNullSource_delegatesToConverterReturningZero() {
        when(mockConverter.convert(null, Long.class)).thenReturn(0L);
        AtomicLong result = LocalTimeConversions.toAtomicLong(null, mockConverter);
        assertNotNull(result);
        assertEquals(0L, result.get());
        verify(mockConverter).convert(null, Long.class);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("validNumericConversions")
    void toAtomicLong_validNumericConversions(String description, Object source, long expected) {
        // No custom converter – pass null.
        AtomicLong result = LocalTimeConversions.toAtomicLong(source, null);
        assertNotNull(result, description);
        assertEquals(expected, result.get(), description);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("validTemporalConversions")
    void toAtomicLong_validTemporalConversions(String description, Object source, long expected) {
        AtomicLong result = LocalTimeConversions.toAtomicLong(source, null);
        assertNotNull(result, description);
        assertEquals(expected, result.get(), description);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("invalidConversions")
    void toAtomicLong_invalidConversions(String description, Object source, Class<? extends Throwable> expectedException) {
        assertThrows(expectedException, () -> LocalTimeConversions.toAtomicLong(source, null), description);
    }

    @Test
    void toAtomicLong_customConverterHandlesMyNumber() {
        MyNumber src = new MyNumber(555L);
        // The custom converter is expected to return a Long for MyNumber.
        when(mockConverter.convert(src, Long.class)).thenReturn(555L);
        AtomicLong result = LocalTimeConversions.toAtomicLong(src, mockConverter);
        assertNotNull(result);
        assertEquals(555L, result.get());
        verify(mockConverter).convert(src, Long.class);
    }

    @Test
    void toAtomicLong_converterThrowsConversionException_isPropagated() {
        String src = "not a number";
        // Simulate a converter that always throws.
        when(mockConverter.convert(src, Long.class)).thenThrow(new ConversionException("cannot convert"));
        ConversionException ex = assertThrows(ConversionException.class, () -> LocalTimeConversions.toAtomicLong(src, mockConverter));
        assertEquals("cannot convert", ex.getMessage());
        verify(mockConverter).convert(src, Long.class);
    }

    @Test
    void toAtomicLong_converterReturnsIncompatibleType_throwsClassCastException() {
        String src = "123";
        // Return a String instead of a Number – this will cause a ClassCastException
        when(mockConverter.convert(src, Long.class)).thenAnswer(invocation -> "123");
        assertThrows(ClassCastException.class, () -> LocalTimeConversions.toAtomicLong(src, mockConverter));
        verify(mockConverter).convert(src, Long.class);
    }

    @Test
    void toAtomicLong_converterReturnsNull_throwsNullPointerException() {
        String src = "456";
        when(mockConverter.convert(src, Long.class)).thenReturn(null);
        assertThrows(NullPointerException.class, () -> LocalTimeConversions.toAtomicLong(src, mockConverter));
        verify(mockConverter).convert(src, Long.class);
    }

    @Test
    void toAtomicLong_nonNullConverterDoesNotHandleType_fallsBackToBuiltInAndFails() {
        // The mock will return null, indicating it cannot handle the type.
        // The method should then attempt its own conversion and ultimately reject the type.
        java.util.Date src = new java.util.Date();
        when(mockConverter.convert(src, Long.class)).thenReturn(null);
        assertThrows(IllegalArgumentException.class, () -> LocalTimeConversions.toAtomicLong(src, mockConverter));
        verify(mockConverter).convert(src, Long.class);
    }
}
