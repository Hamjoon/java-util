package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigDecimal;
import java.math.BigInteger;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.Date;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class BigIntegerConversions_toBigDecimal_Test {

    /**
     * A mock Converter – the method under test does not actually use it, but the signature requires it.
     */
    @Mock
    private Converter mockConverter;

    /* -------------------------------------------------------------
     *  Simple mock Converter implementation for the non‑null converter case
     * ------------------------------------------------------------- */
//     private static class MockConverter extends Converter {
        // No behaviour required – the conversion method ignores the instance.
    }

    private static Stream<Arguments> provideValidBigIntegerInputs() {
        return Stream.of(// Zero
        Arguments.of(BigInteger.ZERO, null, BigDecimal.ZERO, "Convert BigInteger zero to BigDecimal zero."), // Positive large number
        Arguments.of(new BigInteger("12345678901234567890"), null, new BigDecimal("12345678901234567890"), "Convert a positive large BigInteger to an equivalent BigDecimal."), // Negative number
        Arguments.of(new BigInteger("-9876543210987654321"), null, new BigDecimal("-9876543210987654321"), "Convert a negative BigInteger to a matching negative BigDecimal."), // Long.MAX_VALUE wrapped in BigInteger
        Arguments.of(BigInteger.valueOf(Long.MAX_VALUE), null, new BigDecimal(Long.MAX_VALUE), "Convert the maximum long value wrapped in a BigInteger to a BigDecimal."));
    }

    private static Stream<Arguments> provideNullInputHandling() {
        return Stream.of(// Null source should NPE
        Arguments.of(null, null, NullPointerException.class, "Passing a null `from` argument should result in a NullPointerException."));
    }

    private static Stream<Arguments> provideNonBigIntegerTypeHandling() {
        return Stream.of(Arguments.of("12345", null, ClassCastException.class, "Providing a String instead of a BigInteger should cause a ClassCastException."), Arguments.of(12345L, null, ClassCastException.class, "Providing a Long (or any non‑BigInteger) should also trigger a ClassCastException."), Arguments.of(new Date(), null, ClassCastException.class, "Passing a Date object (or any unrelated type) must result in a ClassCastException."));
    }

    private static Stream<Arguments> provideBoundaryBigIntegerValues() {
        // Helper strings for huge numbers
        String manyNines = "9".repeat(1000);
        // 1000 nines
        String manyNinesPositive = manyNines;
        // negative
        String manyNinesNegative = "-" + manyNines;
        return Stream.of(// Long.MIN_VALUE wrapped in BigInteger
        Arguments.of(BigInteger.valueOf(Long.MIN_VALUE), null, new BigDecimal(Long.MIN_VALUE), "Convert the minimum long value wrapped in a BigInteger; result should match the corresponding BigDecimal."), // Integer.MAX_VALUE wrapped in BigInteger
        Arguments.of(BigInteger.valueOf(Integer.MAX_VALUE), null, new BigDecimal(Integer.MAX_VALUE), "Conversion of a typical 32‑bit integer value wrapped in a BigInteger."), // Integer.MIN_VALUE wrapped in BigInteger
        Arguments.of(BigInteger.valueOf(Integer.MIN_VALUE), null, new BigDecimal(Integer.MIN_VALUE), "Conversion of a typical negative 32‑bit integer value wrapped in a BigInteger."), // Explicit zero via constructor
        Arguments.of(new BigInteger("0"), null, BigDecimal.ZERO, "Explicitly construct a zero BigInteger via constructor and verify conversion to BigDecimal.ZERO."), // Extremely large positive (1001‑digit) number: "9" + repeat(1000)
        Arguments.of(new BigInteger("9" + manyNinesPositive), null, new BigDecimal("9" + manyNinesPositive), "Convert an extremely large (1001‑digit) positive BigInteger to ensure the method handles arbitrary size without overflow."), // Extremely large negative (1000‑digit) number
        Arguments.of(new BigInteger(manyNinesNegative), null, new BigDecimal(manyNinesNegative), "Convert an extremely large negative BigInteger to verify sign preservation."));
    }

    @Test
    void toBigDecimal_convertsPositiveBigInteger() {
        // given
        BigInteger source = new BigInteger("12345678901234567890");
        // when
        BigDecimal result = BigIntegerConversions.toBigDecimal(source, mockConverter);
        // then
        assertEquals(new BigDecimal(source), result);
    }

    @Test
    void toBigDecimal_convertsZero() {
        // given
        BigInteger source = BigInteger.ZERO;
        // when
        BigDecimal result = BigIntegerConversions.toBigDecimal(source, mockConverter);
        // then
        assertEquals(BigDecimal.ZERO, result);
    }

    @Test
    void toBigDecimal_convertsNegativeBigInteger() {
        // given
        BigInteger source = new BigInteger("-98765432109876543210");
        // when
        BigDecimal result = BigIntegerConversions.toBigDecimal(source, mockConverter);
        // then
        assertEquals(new BigDecimal(source), result);
    }

    @Test
    void toBigDecimal_convertsVeryLargeBigInteger() {
        // given
        BigInteger source = new BigInteger("1234567890123456789012345678901234567890");
        // when
        BigDecimal result = BigIntegerConversions.toBigDecimal(source, mockConverter);
        // then
        assertEquals(new BigDecimal(source), result);
    }

    @Test
    void toBigDecimal_nullSource_throwsNullPointerException() {
        // given
        Object source = null;
        // when / then
        assertThrows(NullPointerException.class, () -> BigIntegerConversions.toBigDecimal(source, mockConverter));
    }

    @ParameterizedTest(name = "{index}: {3}")
    @MethodSource("provideValidBigIntegerInputs")
    void toBigDecimal_validBigIntegerInputs(Object from, Converter converter, BigDecimal expected, String description) {
        // when
        BigDecimal result = BigIntegerConversions.toBigDecimal(from, converter);
        // then
        assertEquals(expected, result, description);
    }

    @ParameterizedTest(name = "{index}: {3}")
    @MethodSource("provideNullInputHandling")
    void toBigDecimal_nullInputHandling(Object from, Converter converter, Class<? extends Throwable> expectedException, String description) {
        // when / then
        assertThrows(expectedException, () -> BigIntegerConversions.toBigDecimal(from, converter), description);
    }

    @Test
    void toBigDecimal_nullConverter_nonNullSource_succeeds() {
        // given
        BigInteger source = BigInteger.ONE;
        // when
        BigDecimal result = BigIntegerConversions.toBigDecimal(source, null);
        // then
        assertEquals(BigDecimal.ONE, result);
    }

    @ParameterizedTest(name = "{index}: {3}")
    @MethodSource("provideNonBigIntegerTypeHandling")
    void toBigDecimal_nonBigIntegerInputs(Object from, Converter converter, Class<? extends Throwable> expectedException, String description) {
        // when / then
        assertThrows(expectedException, () -> BigIntegerConversions.toBigDecimal(from, converter), description);
    }

    @ParameterizedTest(name = "{index}: {3}")
    @MethodSource("provideBoundaryBigIntegerValues")
    void toBigDecimal_boundaryValues(Object from, Converter converter, BigDecimal expected, String description) {
        // when
        BigDecimal result = BigIntegerConversions.toBigDecimal(from, converter);
        // then
        assertEquals(expected, result, description);
    }
}