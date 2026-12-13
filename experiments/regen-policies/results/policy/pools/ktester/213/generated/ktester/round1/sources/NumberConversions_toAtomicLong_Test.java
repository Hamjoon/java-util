package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.concurrent.atomic.AtomicLong;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mockito;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.time.Instant;
import java.util.Calendar;
import java.util.Date;
import java.util.stream.Stream;
import static org.mockito.ArgumentMatchers.*;

@ExtendWith(MockitoExtension.class)
class NumberConversions_toAtomicLong_Test {

    private Converter converter;

    @BeforeEach
    void setupBeforeEach() {
        // Converter now requires a ConverterOptions instance
//         converter = new Converter(new ConverterOptions());
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear any state that might have been added to the Converter during a test
        // (Converter does not expose a clear method, so we simply drop the reference)
        converter = null;
    }

    private static Stream<org.junit.jupiter.params.provider.Arguments> validConversionsProvider() {
        return Stream.of(// Direct Long
        org.junit.jupiter.params.provider.Arguments.of(1234567890123L, 1234567890123L), // Integer
        org.junit.jupiter.params.provider.Arguments.of(42, 42L), // Numeric String
        org.junit.jupiter.params.provider.Arguments.of("9876543210", 9876543210L), // Decimal String – truncates
        org.junit.jupiter.params.provider.Arguments.of("123.456", 123L), // BigDecimal
        org.junit.jupiter.params.provider.Arguments.of(new BigDecimal("9999999999"), 9999999999L), // BigInteger
        org.junit.jupiter.params.provider.Arguments.of(new BigInteger("777777777777"), 777777777777L));
    }

    private static Stream<org.junit.jupiter.params.provider.Arguments> floatingPointProvider() {
        return Stream.of(org.junit.jupiter.params.provider.Arguments.of(new BigDecimal("123.999"), 123L), org.junit.jupiter.params.provider.Arguments.of(new BigDecimal("-123.456"), -123L), org.junit.jupiter.params.provider.Arguments.of(3.14f, 3L), // Double.NaN → 0
        org.junit.jupiter.params.provider.Arguments.of(Double.NaN, 0L), // Positive infinity → Long.MAX_VALUE
        org.junit.jupiter.params.provider.Arguments.of(Double.POSITIVE_INFINITY, Long.MAX_VALUE), // Negative infinity → Long.MIN_VALUE
        org.junit.jupiter.params.provider.Arguments.of(Double.NEGATIVE_INFINITY, Long.MIN_VALUE));
    }

    private static Stream<org.junit.jupiter.params.provider.Arguments> stringEdgeCasesProvider() {
        return Stream.of(org.junit.jupiter.params.provider.Arguments.of("   42   ", 42L), org.junit.jupiter.params.provider.Arguments.of("-0", 0L), org.junit.jupiter.params.provider.Arguments.of("notANumber", 0L));
    }

    @Test
    void toAtomicLong_fromLong_returnsSameValue() {
        Long source = 123L;
        AtomicLong result = NumberConversions.toAtomicLong(source, converter);
        assertNotNull(result);
        assertEquals(123L, result.get());
    }

    @Test
    void toAtomicLong_fromStringNumber_returnsParsedValue() {
        String source = "456";
        AtomicLong result = NumberConversions.toAtomicLong(source, converter);
        assertNotNull(result);
        assertEquals(456L, result.get());
    }

    @Test
    void toAtomicLong_fromNull_returnsZero() {
        Object source = null;
        AtomicLong result = NumberConversions.toAtomicLong(source, converter);
        assertNotNull(result);
        assertEquals(0L, result.get());
    }

    @Test
    void toAtomicLong_fromAtomicLong_returnsSameValue() {
        AtomicLong source = new AtomicLong(789L);
        AtomicLong result = NumberConversions.toAtomicLong(source, converter);
        assertNotNull(result);
        assertEquals(789L, result.get());
    }

    @Test
    void toAtomicLong_fromDouble_returnsTruncatedLong() {
        Double source = 12.99;
        AtomicLong result = NumberConversions.toAtomicLong(source, converter);
        assertNotNull(result);
        // Converter follows standard Java casting rules for double → long (truncates toward zero)
        assertEquals(12L, result.get());
    }

    /* --------------------------------------------------------------
     *  Valid conversions
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: from={0} → expected={1}")
    @MethodSource("validConversionsProvider")
    void toAtomicLong_validConversions(Object from, long expected) {
        AtomicLong result = NumberConversions.toAtomicLong(from, converter);
        assertNotNull(result);
        assertEquals(expected, result.get());
    }

    /* --------------------------------------------------------------
     *  Null and special values
     * -------------------------------------------------------------- */
    @Test
    void toAtomicLong_nullSource_returnsZero() {
        AtomicLong result = NumberConversions.toAtomicLong(null, converter);
        assertNotNull(result);
        assertEquals(0L, result.get());
    }

    @Test
    void toAtomicLong_booleanTrue_returnsOne() {
        AtomicLong result = NumberConversions.toAtomicLong(true, converter);
        assertEquals(1L, result.get());
    }

    @Test
    void toAtomicLong_booleanFalse_returnsZero() {
        AtomicLong result = NumberConversions.toAtomicLong(false, converter);
        assertEquals(0L, result.get());
    }

//     @Test
//     void toAtomicLong_customConverterOverridesValue() {
//         // Mock a converter that always returns 100 irrespective of the input
//         Converter mock = mock(Converter.class);
//         when(mock.convert(any(), eq(Long.class))).thenReturn(100L);
//         AtomicLong result = NumberConversions.toAtomicLong(null, mock);
//         assertEquals(100L, result.get());
//     }

    /* --------------------------------------------------------------
     *  Floating point handling
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: from={0} → expected={1}")
    @MethodSource("floatingPointProvider")
    void toAtomicLong_floatingPoint(Object from, long expected) {
        AtomicLong result = NumberConversions.toAtomicLong(from, converter);
        assertEquals(expected, result.get());
    }

    /* --------------------------------------------------------------
     *  Temporal types
     * -------------------------------------------------------------- */
    @Test
    void toAtomicLong_dateEpochMillis() {
        Date date = new Date(1622548800000L);
        AtomicLong result = NumberConversions.toAtomicLong(date, converter);
        assertEquals(1622548800000L, result.get());
    }

    @Test
    void toAtomicLong_instantEpochMillis() {
        Instant instant = Instant.ofEpochMilli(1622548800000L);
        AtomicLong result = NumberConversions.toAtomicLong(instant, converter);
        assertEquals(1622548800000L, result.get());
    }

    @Test
    void toAtomicLong_calendarCurrentTime() {
        Calendar cal = Calendar.getInstance();
        long expected = cal.getTimeInMillis();
        AtomicLong result = NumberConversions.toAtomicLong(cal, converter);
        // Allow a small delta because the call may cross a millisecond boundary
        assertTrue(Math.abs(expected - result.get()) <= 5, "Expected calendar millis close to current time");
    }

    /* --------------------------------------------------------------
     *  Boundary values
     * -------------------------------------------------------------- */
    @Test
    void toAtomicLong_longMaxValue_preserved() {
        AtomicLong result = NumberConversions.toAtomicLong(Long.MAX_VALUE, converter);
        assertEquals(Long.MAX_VALUE, result.get());
    }

    @Test
    void toAtomicLong_longMinValue_preserved() {
        AtomicLong result = NumberConversions.toAtomicLong(Long.MIN_VALUE, converter);
        assertEquals(Long.MIN_VALUE, result.get());
    }

    @Test
    void toAtomicLong_bigIntegerOverflow_cappedAtLongMax() {
        // Long.MAX_VALUE + 1
        BigInteger tooBig = new BigInteger("9223372036854775808");
        AtomicLong result = NumberConversions.toAtomicLong(tooBig, converter);
        assertEquals(Long.MAX_VALUE, result.get());
    }

    @Test
    void toAtomicLong_bigIntegerUnderflow_cappedAtLongMin() {
        // Long.MIN_VALUE - 1
        BigInteger tooSmall = new BigInteger("-9223372036854775809");
        AtomicLong result = NumberConversions.toAtomicLong(tooSmall, converter);
        assertEquals(Long.MIN_VALUE, result.get());
    }

    /* --------------------------------------------------------------
     *  String parsing edge cases
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: string=\"{0}\" → expected={1}")
    @MethodSource("stringEdgeCasesProvider")
    void toAtomicLong_stringEdgeCases(String source, long expected) {
        AtomicLong result = NumberConversions.toAtomicLong(source, converter);
        assertEquals(expected, result.get());
    }

    /* --------------------------------------------------------------
     *  Character and numeric code point handling
     * -------------------------------------------------------------- */
    @Test
    void toAtomicLong_characterDigit_returnsUnicodeCodePoint() {
        AtomicLong result = NumberConversions.toAtomicLong('5', converter);
        // '5' == 53
        assertEquals((long) '5', result.get());
    }

    @Test
    void toAtomicLong_characterHighUnicode_returnsCodePoint() {
        char high = '\uFFFF';
        AtomicLong result = NumberConversions.toAtomicLong(high, converter);
        // 65535
        assertEquals((long) high, result.get());
    }

    /* --------------------------------------------------------------
     *  Unsupported type exceptions
     * -------------------------------------------------------------- */
    @Test
    void toAtomicLong_unsupportedObject_throwsIllegalArgumentException() {
        Object unsupported = new Object();
        assertThrows(IllegalArgumentException.class, () -> NumberConversions.toAtomicLong(unsupported, converter));
    }

    @Test
    void toAtomicLong_unsupportedArray_throwsIllegalArgumentException() {
        int[] array = { 1, 2, 3 };
        assertThrows(IllegalArgumentException.class, () -> NumberConversions.toAtomicLong(array, converter));
    }

    @Test
    void toAtomicLong_stringOverflow_throwsNumberFormatException() {
        // Long.MAX_VALUE + 1
        String tooBig = "9223372036854775808";
        assertThrows(NumberFormatException.class, () -> NumberConversions.toAtomicLong(tooBig, converter));
    }

    /* --------------------------------------------------------------
     *  Converter exception propagation
     * -------------------------------------------------------------- */
//     @Test
//     void toAtomicLong_converterThrowsIllegalStateException_propagates() {
//         Converter mock = mock(Converter.class);
//         // Simulate a converter that throws IllegalStateException when asked to convert to Long
//         when(mock.convert(any(), eq(Long.class))).thenThrow(new IllegalStateException("boom"));
//         assertThrows(IllegalStateException.class, () -> NumberConversions.toAtomicLong(123, mock));
//     }

//     @Test
//     void toAtomicLong_converterNullThenThrows_propagatesRuntimeException() {
//         Converter mock = mock(Converter.class);
//         // First call returns null, second call throws RuntimeException
//         when(mock.convert(any(), eq(Long.class))).thenReturn(null).thenThrow(new RuntimeException("second call"));
//         // First invocation – null is interpreted as zero
//         AtomicLong first = NumberConversions.toAtomicLong("456", mock);
//         assertEquals(0L, first.get());
//         // Second invocation – the RuntimeException should bubble up
//         assertThrows(RuntimeException.class, () -> NumberConversions.toAtomicLong("456", mock));
//     }

    /* --------------------------------------------------------------
     *  Null handling edge cases with a throwing converter
     * -------------------------------------------------------------- */
//     @Test
//     void toAtomicLong_nullSourceWithThrowingConverter_throwsNullPointerException() {
//         Converter mock = mock(Converter.class);
//         // Simulate a badly‑behaved converter that dereferences the source argument
//         when(mock.convert(isNull(), eq(Long.class))).thenThrow(new NullPointerException("source is null"));
//         assertThrows(NullPointerException.class, () -> NumberConversions.toAtomicLong(null, mock));
//     }
}