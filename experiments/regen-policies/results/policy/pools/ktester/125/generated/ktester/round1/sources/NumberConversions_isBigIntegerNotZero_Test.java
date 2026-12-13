package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigInteger;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.Mockito;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class NumberConversions_isBigIntegerNotZero_Test {

    /**
     * Provides the basic zero / non‑zero test data.
     */
    private static Stream<Arguments> zeroCheckProvider() {
        return Stream.of(// Zero should return false
        Arguments.of(BigInteger.ZERO, false, "Zero BigInteger should be considered zero"), // Positive non‑zero should return true
        Arguments.of(BigInteger.ONE, true, "Positive non‑zero BigInteger should be true"), // Negative non‑zero should also return true
        Arguments.of(new BigInteger("-12345"), true, "Negative non‑zero BigInteger should be true"));
    }

    private static Stream<Arguments> largeValuesProvider() {
        return Stream.of(// Very large positive number
        Arguments.of(new BigInteger("123456789012345678901234567890"), true, "Large positive BigInteger should be true"), // Very large negative number
        Arguments.of(new BigInteger("-987654321098765432109876543210"), true, "Large negative BigInteger should be true"), // Zero created via valueOf with a non‑null converter
        Arguments.of(BigInteger.valueOf(0L), false, "Zero created via valueOf should still be false even with a converter"));
    }

    @Test
    @DisplayName("Zero BigInteger should return false")
    void testZeroIsNotZero() {
        // given
        BigInteger zero = BigInteger.ZERO;
        // converter is not used by the method
        Converter converter = null;
        // when
        boolean result = NumberConversions.isBigIntegerNotZero(zero, converter);
        // then
        assertFalse(result, "BigInteger.ZERO should be considered zero");
    }

    @Test
    @DisplayName("Positive non‑zero BigInteger should return true")
    void testPositiveNonZero() {
        // given
        BigInteger one = BigInteger.ONE;
        Converter converter = null;
        // when
        boolean result = NumberConversions.isBigIntegerNotZero(one, converter);
        // then
        assertTrue(result, "BigInteger.ONE should be considered non‑zero");
    }

    @Test
    @DisplayName("Negative non‑zero BigInteger should return true")
    void testNegativeNonZero() {
        // given
        BigInteger minusFive = new BigInteger("-5");
        Converter converter = null;
        // when
        boolean result = NumberConversions.isBigIntegerNotZero(minusFive, converter);
        // then
        assertTrue(result, "Negative BigInteger should be considered non‑zero");
    }

    @Test
    @DisplayName("Null argument should throw NullPointerException")
    void testNullArgumentThrows() {
        // given
        Object nullObj = null;
        Converter converter = Mockito.mock(Converter.class);
        // when / then
        assertThrows(NullPointerException.class, () -> NumberConversions.isBigIntegerNotZero(nullObj, converter), "Passing null should result in NullPointerException because of the cast");
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("zeroCheckProvider")
    @DisplayName("Zero and simple non‑zero BigInteger checks")
    void testZeroAndSimpleNonZero(BigInteger input, boolean expected, String description) {
        // given
        // converter is ignored
        Converter converter = Mockito.mock(Converter.class);
        // when
        boolean result = NumberConversions.isBigIntegerNotZero(input, converter);
        // then
        assertEquals(expected, result, description);
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("largeValuesProvider")
    @DisplayName("Large BigInteger values")
    void testLargeValues(BigInteger input, boolean expected, String description) {
        // given – a mock converter to prove the method does not depend on it
        Converter converter = Mockito.mock(Converter.class);
        // when
        boolean result = NumberConversions.isBigIntegerNotZero(input, converter);
        // then
        assertEquals(expected, result, description);
    }

    @Test
    @DisplayName("String argument should throw ClassCastException")
    void testStringArgumentThrows() {
        // given
        Object from = "12345";
        Converter converter = Mockito.mock(Converter.class);
        // when / then
        assertThrows(ClassCastException.class, () -> NumberConversions.isBigIntegerNotZero(from, converter), "A String cannot be cast to BigInteger and should cause ClassCastException");
    }

    @Test
    @DisplayName("BigDecimal argument should throw ClassCastException")
    void testBigDecimalArgumentThrows() {
        // given
        Object from = java.math.BigDecimal.ONE;
        Converter converter = Mockito.mock(Converter.class);
        // when / then
        assertThrows(ClassCastException.class, () -> NumberConversions.isBigIntegerNotZero(from, converter), "A BigDecimal cannot be cast to BigInteger and should cause ClassCastException");
    }

    @Test
    @DisplayName("AtomicLong argument should throw ClassCastException")
    void testAtomicLongArgumentThrows() {
        // given
        Object from = new java.util.concurrent.atomic.AtomicLong(5L);
        Converter converter = Mockito.mock(Converter.class);
        // when / then
        assertThrows(ClassCastException.class, () -> NumberConversions.isBigIntegerNotZero(from, converter), "An AtomicLong cannot be cast to BigInteger and should cause ClassCastException");
    }
}
