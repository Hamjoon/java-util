package com.cedarsoftware.util.convert;

import java.math.BigDecimal;
import java.util.concurrent.atomic.AtomicBoolean;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class AtomicBooleanConversions_toBigDecimal_Test {

    @Mock
    private Converter // not used by the method but required by the signature
    converter;

    /**
     * Supplies combinations of {@link AtomicBoolean} values and the expected
     * {@link BigDecimal} result.
     */
    private static Stream<Arguments> booleanValuesProvider() {
        return Stream.of(Arguments.of(BigDecimal.ONE, new AtomicBoolean(true)), Arguments.of(BigDecimal.ZERO, new AtomicBoolean(false)));
    }

    @Test
    void toBigDecimal_whenAtomicBooleanTrue_returnsOne() {
        // given
        AtomicBoolean source = new AtomicBoolean(true);
        // when
        BigDecimal result = AtomicBooleanConversions.toBigDecimal(source, converter);
        // then
        assertEquals(BigDecimal.ONE, result, "AtomicBoolean true should map to BigDecimal.ONE");
    }

    @Test
    void toBigDecimal_whenAtomicBooleanFalse_returnsZero() {
        // given
        AtomicBoolean source = new AtomicBoolean(false);
        // when
        BigDecimal result = AtomicBooleanConversions.toBigDecimal(source, converter);
        // then
        assertEquals(BigDecimal.ZERO, result, "AtomicBoolean false should map to BigDecimal.ZERO");
    }

    @Test
    void toBigDecimal_whenSourceIsNull_throwsNullPointerException() {
        // given
        Object source = null;
        // when / then
        assertThrows(NullPointerException.class, () -> AtomicBooleanConversions.toBigDecimal(source, converter), "Passing null should result in NullPointerException");
    }

    @Test
    void toBigDecimal_whenSourceIsNotAtomicBoolean_throwsClassCastException() {
        // given
        Object source = "not an atomic boolean";
        // when / then
        assertThrows(ClassCastException.class, () -> AtomicBooleanConversions.toBigDecimal(source, converter), "Passing a non‑AtomicBoolean should result in ClassCastException");
    }

    /**
     * Parameterized test that verifies the conversion works even when the
     * {@code Converter} argument is {@code null}.  The JSON test case supplied
     * by the specification expects this behaviour.
     */
    @ParameterizedTest(name = "toBigDecimal(null converter) with AtomicBoolean({0}) => {1}")
    @MethodSource("booleanValuesProvider")
    void toBigDecimal_withNullConverter_returnsExpected(BigDecimal expected, AtomicBoolean source) {
        // when
        BigDecimal result = AtomicBooleanConversions.toBigDecimal(source, null);
        // then
        assertEquals(expected, result, () -> "AtomicBoolean " + source.get() + " should map to " + expected);
    }
}