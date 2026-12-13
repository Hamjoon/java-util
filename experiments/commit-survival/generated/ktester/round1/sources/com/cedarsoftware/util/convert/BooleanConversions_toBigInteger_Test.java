package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigInteger;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class BooleanConversions_toBigInteger_Test {

    /**
     * A mock Converter – the method under test does not use it, but the signature requires it.
     */
    @Mock
    private Converter mockConverter;

    /**
     * Provides pairs of input {@code Boolean} values and the expected {@link BigInteger}
     * result.  The {@code Converter} argument is always {@code null} in the JSON
     * description, but we pass the injected mock because the method requires it.
     */
    private static Stream<Arguments> normalBooleanProvider() {
        return Stream.of(Arguments.of(Boolean.TRUE, BigInteger.ONE, "Boolean.TRUE should map to BigInteger.ONE"), Arguments.of(Boolean.FALSE, BigInteger.ZERO, "Boolean.FALSE should map to BigInteger.ZERO"));
    }

    /**
     * Supplies a variety of objects that are not {@link Boolean}.  The method
     * attempts to cast them, which should result in {@link ClassCastException}.
     */
    private static Stream<Arguments> nonBooleanProvider() {
        return Stream.of(Arguments.of("true", "String value"), Arguments.of(1, "Integer value"), Arguments.of(new AtomicBoolean(true), "AtomicBoolean value"));
    }

    @Test
    void toBigInteger_trueReturnsOne() {
        // given
        Boolean input = Boolean.TRUE;
        // when
        BigInteger result = BooleanConversions.toBigInteger(input, mockConverter);
        // then
        assertEquals(BigInteger.ONE, result, "Converting Boolean.TRUE should yield BigInteger.ONE");
    }

    @Test
    void toBigInteger_falseReturnsZero() {
        // given
        Boolean input = Boolean.FALSE;
        // when
        BigInteger result = BooleanConversions.toBigInteger(input, mockConverter);
        // then
        assertEquals(BigInteger.ZERO, result, "Converting Boolean.FALSE should yield BigInteger.ZERO");
    }

    @Test
    void toBigInteger_nullThrowsNullPointerException() {
        // given
        Object input = null;
        // when / then
        assertThrows(NullPointerException.class, () -> BooleanConversions.toBigInteger(input, mockConverter), "Passing null should throw NullPointerException because of the cast to Boolean");
    }

    @Test
    void toBigInteger_nonBooleanThrowsClassCastException() {
        // given
        Object input = "not a boolean";
        // when / then
        assertThrows(ClassCastException.class, () -> BooleanConversions.toBigInteger(input, mockConverter), "Passing a non‑Boolean object should result in a ClassCastException");
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("normalBooleanProvider")
    void toBigInteger_normalBooleans(Boolean input, BigInteger expected, String description) {
        // when
        BigInteger result = BooleanConversions.toBigInteger(input, mockConverter);
        // then
        assertEquals(expected, result, description);
    }

    @Test
    void toBigInteger_nullInput_throwsNullPointerException() {
        // given
        Object input = null;
        // when / then
        assertThrows(NullPointerException.class, () -> BooleanConversions.toBigInteger(input, mockConverter), "Passing null should throw NullPointerException because of the cast to Boolean");
    }

    @ParameterizedTest(name = "[{index}] Non‑boolean input: {1}")
    @MethodSource("nonBooleanProvider")
    void toBigInteger_nonBooleanInputs_throwsClassCastException(Object input, String description) {
        // when / then
        assertThrows(ClassCastException.class, () -> BooleanConversions.toBigInteger(input, mockConverter), "Casting a non‑Boolean (" + description + ") should throw ClassCastException");
    }
}
