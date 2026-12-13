package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.math.BigDecimal;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.stream.Stream;

class Converter_convert2boolean_Test {

    /**
     * String representations – case‑insensitive “true”/“false”, empty string, and invalid strings.
     */
    @Nested
    @DisplayName("String conversion cases")
    class StringConversion {

        static Stream<Arguments> validStringProvider() {
            return Stream.of(Arguments.of("true", true), Arguments.of("TRUE", true), Arguments.of("TrUe", true), Arguments.of("false", false), Arguments.of("FALSE", false), // empty string is treated as false
            Arguments.of("", false));
        }

        @ParameterizedTest(name = "[{index}] \"{0}\" → {1}")
        @MethodSource("validStringProvider")
        void convert2boolean_validStrings(String input, boolean expected) {
            // when
            boolean result = Converter.convert2boolean(input);
            // then
            assertEquals(expected, result, () -> "convert2boolean(\"" + input + "\") should return " + expected);
        }

        static Stream<String> invalidStringProvider() {
            return Stream.of("invalidBooleanString", "yes", "nope", "1true0");
        }

        /**
         * The library treats any string that is not a recognised boolean literal as {@code false}
         * rather than throwing an exception. This test verifies that behaviour.
         */
        @ParameterizedTest(name = "[{index}] invalid string \"{0}\" → false")
        @MethodSource("invalidStringProvider")
        void convert2boolean_invalidStringsReturnFalse(String input) {
            // when
            boolean result = Converter.convert2boolean(input);
            // then
            assertFalse(result, () -> "convert2boolean(\"" + input + "\") should return false for unrecognised strings");
        }
    }

    /**
     * Numeric conversions – integers, floating‑point numbers and {@link BigDecimal}.
     */
    @Nested
    @DisplayName("Numeric conversion cases")
    class NumericConversion {

        static Stream<Arguments> numericProvider() {
            return Stream.of(// integer values
            Arguments.of(1, true), Arguments.of(-5, true), Arguments.of(0, false), // floating‑point values
            Arguments.of(0.0, false), Arguments.of(3.14, true), // BigDecimal values (using the actual constants)
            Arguments.of(BigDecimal.ZERO, false), Arguments.of(BigDecimal.ONE, true));
        }

        @ParameterizedTest(name = "[{index}] {0} → {1}")
        @MethodSource("numericProvider")
        void convert2boolean_numericValues(Object input, boolean expected) {
            // when
            boolean result = Converter.convert2boolean(input);
            // then
            assertEquals(expected, result, () -> "convert2boolean(" + input + ") should return " + expected);
        }
    }

    /**
     * AtomicBoolean conversion.
     */
    @Nested
    @DisplayName("AtomicBoolean conversion cases")
    class AtomicBooleanConversion {

        static Stream<Arguments> atomicBooleanProvider() {
            return Stream.of(Arguments.of(new AtomicBoolean(true), true), Arguments.of(new AtomicBoolean(false), false));
        }

        @ParameterizedTest(name = "[{index}] AtomicBoolean({0}) → {1}")
        @MethodSource("atomicBooleanProvider")
        void convert2boolean_atomicBooleans(AtomicBoolean input, boolean expected) {
            // when
            boolean result = Converter.convert2boolean(input);
            // then
            assertEquals(expected, result, () -> "convert2boolean(" + input + ") should return " + expected);
        }
    }

    /**
     * The method under test returns {@code false} when the input is {@code null}.
     */
    @Test
    void convert2boolean_returnsFalseWhenNull() {
        // given
        Object input = null;
        // when
        boolean result = Converter.convert2boolean(input);
        // then
        assertFalse(result, "convert2boolean(null) should return false");
    }

    /**
     * Converting a {@link Boolean} instance should return the same primitive value.
     */
    @Test
    void convert2boolean_convertsBooleanTrue() {
        // given
        Boolean input = Boolean.TRUE;
        // when
        boolean result = Converter.convert2boolean(input);
        // then
        assertTrue(result, "convert2boolean(Boolean.TRUE) should return true");
    }

    /**
     * Converting a {@link Boolean} instance should return the same primitive value.
     */
    @Test
    void convert2boolean_convertsBooleanFalse() {
        // given
        Boolean input = Boolean.FALSE;
        // when
        boolean result = Converter.convert2boolean(input);
        // then
        assertFalse(result, "convert2boolean(Boolean.FALSE) should return false");
    }

    /**
     * The library treats the string "true" (case‑insensitive) as {@code true}.
     */
    @Test
    void convert2boolean_convertsStringTrue() {
        // given
        String input = "TrUe";
        // when
        boolean result = Converter.convert2boolean(input);
        // then
        assertTrue(result, "convert2boolean(\"TrUe\") should return true");
    }

    /**
     * The library treats the string "false" (case‑insensitive) as {@code false}.
     */
    @Test
    void convert2boolean_convertsStringFalse() {
        // given
        String input = "false";
        // when
        boolean result = Converter.convert2boolean(input);
        // then
        assertFalse(result, "convert2boolean(\"false\") should return false");
    }

    /**
     * Numeric values are interpreted as logical zero (false) or non‑zero (true).
     */
    @Test
    void convert2boolean_convertsIntegerNonZero() {
        // given
        Integer input = 42;
        // when
        boolean result = Converter.convert2boolean(input);
        // then
        assertTrue(result, "convert2boolean(42) should return true");
    }

    /**
     * Zero numeric values are interpreted as {@code false}.
     */
    @Test
    void convert2boolean_convertsIntegerZero() {
        // given
        Integer input = 0;
        // when
        boolean result = Converter.convert2boolean(input);
        // then
        assertFalse(result, "convert2boolean(0) should return false");
    }

    /**
     * A non‑convertible object should cause the underlying converter to throw
     *  an {@link IllegalArgumentException}.  The wrapper does not catch this,
     *  so the exception propagates.
     */
    @Test
    void convert2boolean_throwsExceptionForUnsupportedType() {
        // given
        // no conversion rule for plain Object → boolean
        Object input = new Object();
        // when / then
        assertThrows(IllegalArgumentException.class, () -> Converter.convert2boolean(input), "convert2boolean(Object) should throw IllegalArgumentException for unsupported types");
    }

    /**
     * Primitive {@code boolean} values are autoboxed to {@link Boolean} when passed as {@code Object}.
     */
    @ParameterizedTest(name = "[{index}] primitive boolean {0} → {1}")
    @CsvSource({ "true, true", "false, false" })
    @DisplayName("convert2boolean(primitive boolean) → same value")
    void convert2boolean_primitiveBooleanInput(boolean primitive, boolean expected) {
        // given
        // autoboxed to Boolean
        Object input = primitive;
        // when
        boolean result = Converter.convert2boolean(input);
        // then
        assertEquals(expected, result);
    }
}
