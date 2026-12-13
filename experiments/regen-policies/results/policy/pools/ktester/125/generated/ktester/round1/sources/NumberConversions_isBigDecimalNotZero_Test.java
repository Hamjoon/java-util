package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigDecimal;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mockito;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class NumberConversions_isBigDecimalNotZero_Test {

    @Mock
    private Converter // Converter is not used by the method but required for the signature
    converter;

    /**
     * Supplies a mixture of zero‑scale, large‑magnitude, tiny‑magnitude
     * and non‑null‑converter scenarios.
     *
     * Each {@link Arguments} entry contains:
     * <ol>
     *   <li>the {@code from} object (always a {@link BigDecimal})</li>
     *   <li>a {@link Converter} instance (null or a Mockito mock)</li>
     *   <li>the expected boolean result</li>
     * </ol>
     */
    private static Stream<Arguments> provideVariousBigDecimalCases() {
        return Stream.of(// Zero with a non‑zero scale – still zero
        Arguments.of(new BigDecimal("0.00"), null, false), // Zero expressed in scientific notation – still zero
        Arguments.of(new BigDecimal("0E-10"), null, false), // Large positive magnitude
        Arguments.of(new BigDecimal("12345678901234567890"), null, true), // Large negative magnitude
        Arguments.of(new BigDecimal("-98765432109876543210"), null, true), // Very small positive non‑zero
        Arguments.of(new BigDecimal("0.0000000000000000001"), null, true), // Very small negative non‑zero
        Arguments.of(new BigDecimal("-0.0000000000000000001"), null, true), // Non‑null converter – the method should ignore it
        Arguments.of(new BigDecimal("5"), Mockito.mock(Converter.class), true));
    }

    /**
     * Supplies cases that are expected to throw an exception.
     *
     * Each {@link Arguments} entry contains:
     * <ol>
     *   <li>the {@code from} argument (null or wrong type)</li>
     *   <li>the expected exception class</li>
     * </ol>
     */
    private static Stream<Arguments> provideExceptionCases() {
        return Stream.of(// Null argument – NPE because of the cast
        Arguments.of(null, NullPointerException.class), // Wrong type – ClassCastException from the cast
        Arguments.of(Integer.valueOf(5), ClassCastException.class));
    }

    @Test
    @DisplayName("Zero BigDecimal should return false")
    void zeroBigDecimalReturnsFalse() {
        // given
        BigDecimal zero = BigDecimal.ZERO;
        // when
        boolean result = NumberConversions.isBigDecimalNotZero(zero, converter);
        // then
        assertFalse(result, "BigDecimal.ZERO must be considered zero");
    }

    @Test
    @DisplayName("Non‑zero BigDecimal should return true")
    void nonZeroBigDecimalReturnsTrue() {
        // given
        BigDecimal nonZero = new BigDecimal("123.45");
        // when
        boolean result = NumberConversions.isBigDecimalNotZero(nonZero, converter);
        // then
        assertTrue(result, "A non‑zero BigDecimal must be reported as not zero");
    }

    @Test
    @DisplayName("Null argument should throw NullPointerException")
    void nullArgumentThrowsNPE() {
        // given
        Object nullObj = null;
        // when / then
        assertThrows(NullPointerException.class, () -> NumberConversions.isBigDecimalNotZero(nullObj, converter), "Passing null should result in a NullPointerException");
    }

    @Test
    @DisplayName("Non‑BigDecimal argument should throw ClassCastException")
    void nonBigDecimalArgumentThrowsClassCastException() {
        // given
        Integer notABigDecimal = 42;
        // when / then
        assertThrows(ClassCastException.class, () -> NumberConversions.isBigDecimalNotZero(notABigDecimal, converter), "Passing a non‑BigDecimal should result in a ClassCastException");
    }

    @ParameterizedTest(name = "[{index}] from={0} (converter={1}) ⇒ expected={2}")
    @MethodSource("provideVariousBigDecimalCases")
    @DisplayName("Various BigDecimal values with optional non‑null Converter")
    void testVariousBigDecimalScenarios(Object from, Converter conv, boolean expected) {
        // when
        boolean result = NumberConversions.isBigDecimalNotZero(from, conv);
        // then
        assertEquals(expected, result, () -> "Unexpected result for input: " + from + " with converter " + conv);
    }

    @ParameterizedTest(name = "[{index}] from={0} ⇒ throws {1}")
    @MethodSource("provideExceptionCases")
    @DisplayName("Exception scenarios for invalid inputs")
    void testExceptionScenarios(Object from, Class<? extends Throwable> expectedException) {
        assertThrows(expectedException, () -> NumberConversions.isBigDecimalNotZero(from, null), () -> "Expected " + expectedException.getSimpleName() + " for input: " + from);
    }
}
