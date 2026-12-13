package com.cedarsoftware.util.convert;

import java.math.BigDecimal;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigInteger;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mockito;

@ExtendWith(MockitoExtension.class)
class NumberConversions_isBigDecimalNotZero_Test {

    /**
     * A mock {@link Converter}. The method under test does not use it, but the signature requires it.
     */
    @Mock
    private Converter mockConverter;

    // -----------------------------------------------------------------
    static Stream<Arguments> zeroBigDecimalProvider() {
        return Stream.of(// from, converter, expected
        Arguments.of(BigDecimal.ZERO, null, false), Arguments.of(new BigDecimal("0.00"), null, false));
    }

    // -----------------------------------------------------------------
    static Stream<Arguments> nonZeroBigDecimalProvider() {
        return Stream.of(Arguments.of(new BigDecimal("123.45"), null, true), Arguments.of(new BigDecimal("-0.001"), null, true), Arguments.of(new BigDecimal("0.0001"), null, true), // non‑zero with a real mock (should be ignored)
        Arguments.of(new BigDecimal("10"), mockStaticConverter(), true));
    }

    // -----------------------------------------------------------------
    static Stream<Arguments> zeroRepresentationVariationsProvider() {
        return Stream.of(Arguments.of(new BigDecimal("-0.00"), null, false), Arguments.of(BigDecimal.valueOf(-0.0), null, false), Arguments.of(new BigDecimal("0E+5"), null, false), Arguments.of(new BigDecimal(BigInteger.ZERO, -3), null, false));
    }

    // -----------------------------------------------------------------
    static Stream<Arguments> largeMagnitudeProvider() {
        return Stream.of(Arguments.of(new BigDecimal("123456789012345678901234567890"), null, true), Arguments.of(new BigDecimal("-999999999999999999999999999999"), null, true));
    }

    // -----------------------------------------------------------------
    static Stream<Arguments> converterSideEffectProvider() {
        Converter explodingConverter = Mockito.mock(Converter.class, invocation -> {
            throw new RuntimeException("Should not be called");
        });
        return Stream.of(Arguments.of(new BigDecimal("1"), explodingConverter, true), Arguments.of(BigDecimal.ZERO, explodingConverter, false));
    }

    // -----------------------------------------------------------------
    static Stream<Arguments> exceptionCasesProvider() {
        return Stream.of(// null 'from' -> NullPointerException (cast on null)
        Arguments.of(null, null, NullPointerException.class), // non‑BigDecimal object -> ClassCastException
        Arguments.of(Integer.valueOf(5), null, ClassCastException.class), // String cannot be cast to BigDecimal
        Arguments.of("123", null, ClassCastException.class));
    }

    /* --------------------------------------------------------------------- */
    private static Converter mockStaticConverter() {
        // Simple Mockito mock; no behaviour is required because the method never calls it.
        return Mockito.mock(Converter.class);
    }

    @Test
    @DisplayName("Non‑zero positive BigDecimal returns true")
    void nonZeroPositiveReturnsTrue() {
        // given
        BigDecimal value = new BigDecimal("123.45");
        // when
        boolean result = NumberConversions.isBigDecimalNotZero(value, mockConverter);
        // then
        assertTrue(result, "A positive non‑zero BigDecimal should be considered not zero");
    }

    @Test
    @DisplayName("Non‑zero negative BigDecimal returns true")
    void nonZeroNegativeReturnsTrue() {
        // given
        BigDecimal value = new BigDecimal("-0.0001");
        // when
        boolean result = NumberConversions.isBigDecimalNotZero(value, mockConverter);
        // then
        assertTrue(result, "A negative non‑zero BigDecimal should be considered not zero");
    }

    @Test
    @DisplayName("Zero BigDecimal returns false")
    void zeroReturnsFalse() {
        // given
        BigDecimal value = BigDecimal.ZERO;
        // when
        boolean result = NumberConversions.isBigDecimalNotZero(value, mockConverter);
        // then
        assertFalse(result, "Zero should be reported as zero");
    }

    @Test
    @DisplayName("Null argument throws NullPointerException")
    void nullArgumentThrowsNPE() {
        // given
        Object value = null;
        // when / then
        assertThrows(NullPointerException.class, () -> NumberConversions.isBigDecimalNotZero(value, mockConverter), "Passing null should result in a NullPointerException");
    }

    @ParameterizedTest(name = "{index} => from={0}, converter={1}, expected={2}")
    @MethodSource("zeroBigDecimalProvider")
    @DisplayName("Zero BigDecimal values return false")
    void zeroBigDecimalValues(BigDecimal from, Converter converter, boolean expected) {
        // when
        boolean result = NumberConversions.isBigDecimalNotZero(from, converter);
        // then
        assertFalse(result, "Zero value should be reported as false");
    }

    @ParameterizedTest(name = "{index} => from={0}, converter={1}, expected={2}")
    @MethodSource("nonZeroBigDecimalProvider")
    @DisplayName("Non‑zero BigDecimal values return true")
    void nonZeroBigDecimalValues(BigDecimal from, Converter converter, boolean expected) {
        // when
        boolean result = NumberConversions.isBigDecimalNotZero(from, converter);
        // then
        assertTrue(result, "Non‑zero value should be reported as true");
    }

    @ParameterizedTest(name = "{index} => from={0}, converter={1}, expected={2}")
    @MethodSource("zeroRepresentationVariationsProvider")
    @DisplayName("Various zero representations are treated as zero")
    void zeroRepresentationVariations(BigDecimal from, Converter converter, boolean expected) {
        boolean result = NumberConversions.isBigDecimalNotZero(from, converter);
        assertFalse(result, "All zero representations must return false");
    }

    @ParameterizedTest(name = "{index} => from={0}, converter={1}, expected={2}")
    @MethodSource("largeMagnitudeProvider")
    @DisplayName("Large magnitude non‑zero values return true")
    void largeMagnitudeNonZero(BigDecimal from, Converter converter, boolean expected) {
        boolean result = NumberConversions.isBigDecimalNotZero(from, converter);
        assertTrue(result, "Large non‑zero values must return true");
    }

    @ParameterizedTest(name = "{index} => from={0}, converter={1}, expected={2}")
    @MethodSource("converterSideEffectProvider")
    @DisplayName("Converter side‑effects are ignored")
    void converterSideEffectsIgnored(BigDecimal from, Converter converter, boolean expected) {
        boolean result = NumberConversions.isBigDecimalNotZero(from, converter);
        assertEquals(expected, result, "Result must depend only on the BigDecimal value, not on the Converter");
    }

    @ParameterizedTest(name = "{index} => from={0}, converter={1}, expected={2}")
    @MethodSource("exceptionCasesProvider")
    @DisplayName("Invalid or edge‑case inputs throw expected exceptions")
    void invalidInputsThrowException(Object from, Converter converter, Class<? extends Throwable> expectedException) {
        assertThrows(expectedException, () -> NumberConversions.isBigDecimalNotZero(from, converter), "Expected " + expectedException.getSimpleName() + " for input: " + from);
    }
}
