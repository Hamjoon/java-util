package com.cedarsoftware.util.convert;

import java.math.BigInteger;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import static org.junit.jupiter.api.Assertions.*;
import java.math.BigDecimal;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import java.util.concurrent.atomic.AtomicBoolean;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

@ExtendWith(MockitoExtension.class)
class NumberConversions_integerTypeToBigInteger_Test {

    /**
     * The Converter instance used for all tests.
     */
    private static Converter converter;

    /**
     * The default {@link Converter} used for most test cases (when a custom converter is not required).
     */
    private static Converter defaultConverter;

    /**
     * The mock {@link Converter} used for the tests that need a custom converter.
     */
    @Mock
    private static Converter mockConverter;

    /**
     * Minimal class to simulate a user‑defined type that a custom {@link Converter}
     * can handle.
     */
    private static final class CustomNumber {

        private final int value;

        CustomNumber(int value) {
            this.value = value;
        }

        public int getValue() {
            return value;
        }
    }

    //     @BeforeAll
    static void setupBeforeAll() {
        // Initialise a generic mock – individual tests that need a specific behaviour
        // will replace it with a more specialised mock.
        mockConverter = Mockito.mock(Converter.class);
    }

    //     @AfterAll
    static void teardownAfterAll() {
        mockConverter = null;
    }

    private static Stream<Arguments> successfulConversionsProvider() {
        return Stream.of(// ---- Successful Conversions ----
        Arguments.of("Convert an Integer to BigInteger.", 42, null, BigInteger.valueOf(42)), Arguments.of("Convert a Long to BigInteger.", 1_234_567_890_123L, null, BigInteger.valueOf(1_234_567_890_123L)), Arguments.of("Convert a Short to BigInteger.", (short) 5, null, BigInteger.valueOf(5)), Arguments.of("Convert a negative Byte to BigInteger.", (byte) -7, null, BigInteger.valueOf(-7)), Arguments.of("Convert a BigInteger that fits in a long.", new BigInteger("999999999999999999"), null, BigInteger.valueOf(999_999_999_999_999_999L)), Arguments.of("Convert a numeric String.", "12345", null, BigInteger.valueOf(12_345)), Arguments.of("Convert a Double (truncates fractional part).", 3.14d, null, BigInteger.valueOf(3)), // ---- Boundary Long Values ----
        Arguments.of("Maximum long value.", Long.MAX_VALUE, null, BigInteger.valueOf(Long.MAX_VALUE)), Arguments.of("Minimum long value.", Long.MIN_VALUE, null, BigInteger.valueOf(Long.MIN_VALUE)), Arguments.of("Zero long.", 0L, null, BigInteger.ZERO), Arguments.of("Negative long.", -123_456_789L, null, BigInteger.valueOf(-123_456_789L)), // ---- String Variations ----
        Arguments.of("String with surrounding whitespace.", "   98765   ", null, BigInteger.valueOf(98_765)), Arguments.of("Negative numeric String.", "-3210", null, BigInteger.valueOf(-3_210)), // ---- Floating‑Point Types ----
        Arguments.of("Float value (truncated).", 5.99f, null, BigInteger.valueOf(5)), Arguments.of("Negative Double value (truncated).", -2.5d, null, BigInteger.valueOf(-2)), Arguments.of("BigDecimal (fraction discarded).", new BigDecimal("12345.67"), null, BigInteger.valueOf(12_345)), // ---- Atomic Number Types ----
        Arguments.of("AtomicInteger unwrapped.", new AtomicInteger(42), null, BigInteger.valueOf(42)), Arguments.of("AtomicLong unwrapped.", new AtomicLong(9_876_543_210L), null, BigInteger.valueOf(9_876_543_210L)), // ---- BigInteger Edge Cases – Overflow ----
        Arguments.of("BigInteger just above Long.MAX_VALUE (overflow to Long.MIN_VALUE).", new BigInteger("9223372036854775808"), null, BigInteger.valueOf(Long.MIN_VALUE)), Arguments.of("BigInteger just below Long.MIN_VALUE (underflow to Long.MAX_VALUE).", new BigInteger("-9223372036854775809"), null, BigInteger.valueOf(Long.MAX_VALUE)), // ---- Custom Converter Edge Cases (successful) ----
        Arguments.of("Custom converter returning long 77.", new CustomNumber(77), customConverterReturning77(), BigInteger.valueOf(77)));
    }

    private static Stream<Arguments> exceptionCasesProvider() {
        return Stream.of(// ---- String Variations (invalid) ----
        Arguments.of("Non‑numeric String should cause NumberFormatException.", "notANumber", null, NumberFormatException.class), // ---- Atomic Number Types (unsupported) ----
        Arguments.of("AtomicBoolean is not numeric – IllegalArgumentException expected.", new AtomicBoolean(true), null, IllegalArgumentException.class), // ---- Null and Unsupported Types ----
        Arguments.of("Null source should cause NullPointerException.", null, null, NullPointerException.class), Arguments.of("Boolean source is unsupported – IllegalArgumentException expected.", true, null, IllegalArgumentException.class), // ---- Custom Converter Edge Cases (error) ----
        Arguments.of("Custom converter returns null – NullPointerException expected.", "ignored", customConverterReturningNull(), NullPointerException.class), Arguments.of("Custom converter throws RuntimeException – should be propagated.", "any", customConverterThrowingRuntimeException(), RuntimeException.class), // ---- Unsupported Types ----
        Arguments.of("Plain Object is unsupported – IllegalArgumentException expected.", new Object(), null, IllegalArgumentException.class));
    }

    /**
     * @return a mock {@link Converter} that returns the long value 77 for any input.
     */
    private static Converter customConverterReturning77() {
        Converter mock = Mockito.mock(Converter.class);
        Mockito.when(mock.convert(Mockito.any(), Mockito.eq(Long.class))).thenReturn(77L);
        Mockito.when(mock.convert(Mockito.any(), Mockito.eq(Number.class))).thenReturn(77L);
        return mock;
    }

    /**
     * @return a mock {@link Converter} that returns {@code null} for any conversion request.
     */
    private static Converter customConverterReturningNull() {
        Converter mock = Mockito.mock(Converter.class);
        Mockito.when(mock.convert(Mockito.any(), Mockito.any())).thenReturn(null);
        return mock;
    }

    /**
     * @return a mock {@link Converter} that throws a {@link RuntimeException} when invoked.
     */
    private static Converter customConverterThrowingRuntimeException() {
        Converter mock = Mockito.mock(Converter.class);
        Mockito.when(mock.convert(Mockito.any(), Mockito.any())).thenThrow(new RuntimeException("Intentional exception from custom converter"));
        return mock;
    }

    @Test
    void shouldConvertIntegerToBigInteger() {
        Integer source = 42;
        BigInteger result = NumberConversions.integerTypeToBigInteger(source, null);
        assertEquals(BigInteger.valueOf(42L), result, "Integer should be converted to the same numeric value");
    }

    @Test
    void shouldConvertLongToBigInteger() {
        Long source = 1_234_567_890_123L;
        BigInteger result = NumberConversions.integerTypeToBigInteger(source, null);
        assertEquals(BigInteger.valueOf(1_234_567_890_123L), result);
    }

    @Test
    void shouldConvertShortToBigInteger() {
        Short source = 7;
        BigInteger result = NumberConversions.integerTypeToBigInteger(source, null);
        assertEquals(BigInteger.valueOf(7L), result);
    }

    @Test
    void shouldConvertByteToBigInteger() {
        Byte source = 9;
        BigInteger result = NumberConversions.integerTypeToBigInteger(source, null);
        assertEquals(BigInteger.valueOf(9L), result);
    }

    @Test
    void shouldConvertAtomicIntegerToBigInteger() {
        AtomicInteger source = new AtomicInteger(15);
        BigInteger result = NumberConversions.integerTypeToBigInteger(source, null);
        assertEquals(BigInteger.valueOf(15L), result);
    }

    @Test
    void shouldConvertAtomicLongToBigInteger() {
        AtomicLong source = new AtomicLong(12345L);
        BigInteger result = NumberConversions.integerTypeToBigInteger(source, null);
        assertEquals(BigInteger.valueOf(12345L), result);
    }

    @Test
    void shouldReturnZeroWhenSourceIsNull() {
        // According to NumberConversions.toLong, a null source yields 0L.
        BigInteger result = NumberConversions.integerTypeToBigInteger(null, null);
        assertEquals(BigInteger.ZERO, result);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("successfulConversionsProvider")
    void shouldConvertSuccessfully(String description, Object from, Converter custom, BigInteger expected) {
        // may be null – the conversion method is expected to handle that
        Converter used = custom;
        BigInteger result = NumberConversions.integerTypeToBigInteger(from, used);
        assertEquals(expected, result, description);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("exceptionCasesProvider")
    void shouldThrowException(String description, Object from, Converter custom, Class<? extends Throwable> expectedException) {
        // may be null
        Converter used = custom;
        assertThrows(expectedException, () -> NumberConversions.integerTypeToBigInteger(from, used), description);
    }
}
