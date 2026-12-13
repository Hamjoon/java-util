package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.time.DayOfWeek;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class Converter_convert2AtomicBoolean_Test {

    /**
     * Helper class used only for the custom‑converter test.
     */
    private static final class BadConversion {
        // no fields needed
    }

    private static Stream<Arguments> primitiveBooleanProvider() {
        return Stream.of(Arguments.of(Boolean.TRUE, true), Arguments.of(Boolean.FALSE, false));
    }

    private static Stream<Arguments> booleanWrapperProvider() {
        return Stream.of(Arguments.of(Boolean.TRUE, true), Arguments.of(Boolean.FALSE, false));
    }

    private static Stream<Arguments> stringProvider() {
        return Stream.of(Arguments.of("true", true), Arguments.of("FALSE", false), Arguments.of("TrUe", true), Arguments.of("", false));
    }

    private static Stream<Arguments> numericProvider() {
        return Stream.of(Arguments.of(1, true), Arguments.of(0, false), Arguments.of(12345, true), Arguments.of(0.0, false), Arguments.of(-7.3, true));
    }

    private static Stream<Arguments> atomicProvider() {
        return Stream.of(Arguments.of(new AtomicBoolean(true), true), Arguments.of(new AtomicBoolean(false), false), Arguments.of(new AtomicInteger(0), false), Arguments.of(new AtomicInteger(42), true), Arguments.of(new AtomicLong(0L), false), Arguments.of(new AtomicLong(99L), true));
    }

    private static Stream<Arguments> unsupportedProvider() {
        return Stream.of(Arguments.of(new Object()), Arguments.of(UUID.randomUUID()), Arguments.of(new int[] { 1, 2, 3 }), Arguments.of(DayOfWeek.MONDAY));
    }

    /**
     * When the source value is {@code null} the method must return a new
     * {@code AtomicBoolean} with the value {@code false}.
     */
    @Test
    void convert2AtomicBoolean_nullInput_returnsFalseAtomicBoolean() {
        AtomicBoolean result = Converter.convert2AtomicBoolean(null);
        assertNotNull(result, "Result should never be null");
        assertFalse(result.get(), "AtomicBoolean should be false for null input");
    }

    /**
     * Converting a {@link Boolean} value should preserve its truth value.
     */
    @Test
    void convert2AtomicBoolean_booleanTrue_returnsTrueAtomicBoolean() {
        AtomicBoolean result = Converter.convert2AtomicBoolean(Boolean.TRUE);
        assertTrue(result.get(), "AtomicBoolean should be true when source is Boolean.TRUE");
    }

    /**
     * The library supports conversion from a {@link String} representation of a boolean.
     */
    @Test
    void convert2AtomicBoolean_stringTrue_returnsTrueAtomicBoolean() {
        AtomicBoolean result = Converter.convert2AtomicBoolean("true");
        assertTrue(result.get(), "AtomicBoolean should be true when source is the string \"true\"");
    }

    @ParameterizedTest(name = "[{index}] primitive boolean {0} → {1}")
    @MethodSource("primitiveBooleanProvider")
    void convert2AtomicBoolean_primitiveBoolean_inputs(Boolean input, boolean expected) {
        AtomicBoolean result = Converter.convert2AtomicBoolean(input);
        assertEquals(expected, result.get(), () -> "AtomicBoolean should be " + expected + " for primitive boolean " + input);
    }

    @ParameterizedTest(name = "[{index}] Boolean wrapper {0} → {1}")
    @MethodSource("booleanWrapperProvider")
    void convert2AtomicBoolean_booleanWrapper_inputs(Boolean input, boolean expected) {
        AtomicBoolean result = Converter.convert2AtomicBoolean(input);
        assertEquals(expected, result.get(), () -> "AtomicBoolean should be " + expected + " for Boolean wrapper " + input);
    }

    @ParameterizedTest(name = "[{index}] String \"{0}\" → {1}")
    @MethodSource("stringProvider")
    void convert2AtomicBoolean_stringInputs(String input, boolean expected) {
        AtomicBoolean result = Converter.convert2AtomicBoolean(input);
        assertEquals(expected, result.get(), () -> "AtomicBoolean should be " + expected + " for string \"" + input + "\"");
    }

    @ParameterizedTest(name = "[{index}] Numeric {0} → {1}")
    @MethodSource("numericProvider")
    void convert2AtomicBoolean_numericInputs(Number input, boolean expected) {
        AtomicBoolean result = Converter.convert2AtomicBoolean(input);
        assertEquals(expected, result.get(), () -> "AtomicBoolean should be " + expected + " for numeric value " + input);
    }

    @ParameterizedTest(name = "[{index}] Atomic source {0} → {1}")
    @MethodSource("atomicProvider")
    void convert2AtomicBoolean_atomicInputs(Object input, boolean expected) {
        AtomicBoolean result = Converter.convert2AtomicBoolean(input);
        assertEquals(expected, result.get(), () -> "AtomicBoolean should be " + expected + " for atomic source " + input);
    }

    @ParameterizedTest(name = "[{index}] Unsupported type {0}")
    @MethodSource("unsupportedProvider")
    void convert2AtomicBoolean_unsupportedTypes_throwsIllegalArgumentException(Object input) {
        assertThrows(IllegalArgumentException.class, () -> Converter.convert2AtomicBoolean(input), () -> "Conversion of " + input.getClass().getSimpleName() + " should throw IllegalArgumentException");
    }

    @Test
    void convert2AtomicBoolean_customConversionException_isPropagated() {
        // Register a conversion that deliberately throws IllegalStateException
        Converter.addConversion(BadConversion.class, AtomicBoolean.class, (from, conv) -> {
            throw new IllegalStateException("deliberate failure");
        });
        BadConversion bad = new BadConversion();
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> Converter.convert2AtomicBoolean(bad), "The IllegalStateException from the custom converter must be propagated");
        assertEquals("deliberate failure", ex.getMessage());
    }
}