package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class BooleanConversions_toFloat_Test {

    /**
     * Converter instance used for the tests – the method under test does not actually use it.
     */
    private static Converter converter;

    @BeforeAll
    static void setupBeforeAll() {
        // The Converter constructor that takes ConverterOptions cannot be used because
        // ConverterOptions is abstract. The conversion logic does not depend on the
        // Converter instance, so we simply leave it {@code null}.
        converter = null;
    }

    @AfterAll
    static void teardownAfterAll() {
        converter = null;
    }

    /**
     * Provides arguments for valid Boolean conversions.
     *
     * Each argument consists of:
     * <ul>
     *   <li>The {@code from} object (Boolean.TRUE, Boolean.FALSE, or a new Boolean instance).</li>
     *   <li>The {@code converter} argument (either the real {@link Converter} or {@code null}).</li>
     *   <li>The expected Float result (CommonValues.FLOAT_ONE or CommonValues.FLOAT_ZERO).</li>
     * </ul>
     */
    private static Stream<Arguments> validBooleanProvider() {
        return Stream.of(// Constant Boolean values with a real Converter (null is fine for the test)
        Arguments.of(Boolean.TRUE, converter, CommonValues.FLOAT_ONE), Arguments.of(Boolean.FALSE, converter, CommonValues.FLOAT_ZERO), // Constant Boolean values with a null Converter (allowed)
        Arguments.of(Boolean.TRUE, null, CommonValues.FLOAT_ONE), Arguments.of(Boolean.FALSE, null, CommonValues.FLOAT_ZERO), // New Boolean instances (using Boolean.valueOf to avoid the deprecated constructor)
        Arguments.of(Boolean.valueOf(true), converter, CommonValues.FLOAT_ONE), Arguments.of(Boolean.valueOf(false), converter, CommonValues.FLOAT_ZERO), // New Boolean instances with null Converter
        Arguments.of(Boolean.valueOf(true), null, CommonValues.FLOAT_ONE), Arguments.of(Boolean.valueOf(false), null, CommonValues.FLOAT_ZERO));
    }

    /**
     * Provides arguments for invalid or edge‑case inputs that should result in exceptions.
     *
     * Each argument consists of:
     * <ul>
     *   <li>The {@code from} object (null, a String, an AtomicBoolean, etc.).</li>
     *   <li>The {@code converter} argument (always {@code null} for these cases).</li>
     *   <li>The expected exception class.</li>
     * </ul>
     */
    private static Stream<Arguments> invalidInputProvider() {
        return Stream.of(// Null source – NullPointerException is thrown during the cast
        Arguments.of(null, null, NullPointerException.class), // Wrong type – ClassCastException when casting to Boolean
        Arguments.of("true", null, ClassCastException.class), // AtomicBoolean is not a Boolean instance
        Arguments.of(new java.util.concurrent.atomic.AtomicBoolean(true), null, ClassCastException.class));
    }

    @Test
    @DisplayName("toFloat returns 1.0f for Boolean.TRUE")
    void toFloat_True_ReturnsOne() {
        // GIVEN
        Boolean source = Boolean.TRUE;
        // WHEN
        Float result = BooleanConversions.toFloat(source, converter);
        // THEN
        assertEquals(CommonValues.FLOAT_ONE, result, "Conversion of Boolean.TRUE should yield CommonValues.FLOAT_ONE");
    }

    @Test
    @DisplayName("toFloat returns 0.0f for Boolean.FALSE")
    void toFloat_False_ReturnsZero() {
        // GIVEN
        Boolean source = Boolean.FALSE;
        // WHEN
        Float result = BooleanConversions.toFloat(source, converter);
        // THEN
        assertEquals(CommonValues.FLOAT_ZERO, result, "Conversion of Boolean.FALSE should yield CommonValues.FLOAT_ZERO");
    }

    @Test
    @DisplayName("toFloat throws NullPointerException when source is null")
    void toFloat_Null_ThrowsNPE() {
        // GIVEN
        Object source = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> BooleanConversions.toFloat(source, converter), "Passing null should result in NullPointerException");
    }

    @Test
    @DisplayName("toFloat throws ClassCastException when source is not a Boolean")
    void toFloat_NonBoolean_ThrowsClassCastException() {
        // GIVEN
        Object source = "not a boolean";
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> BooleanConversions.toFloat(source, converter), "Passing a non‑Boolean should result in ClassCastException");
    }

    @ParameterizedTest(name = "[{index}] from={0}, converter={1} → expected={2}")
    @MethodSource("validBooleanProvider")
    @DisplayName("Valid Boolean inputs are converted to the correct Float")
    void toFloat_ValidBooleans_ReturnsExpected(Object from, Converter conv, Float expected) {
        // WHEN
        Float result = BooleanConversions.toFloat(from, conv);
        // THEN
        assertEquals(expected, result, () -> "Expected conversion of " + from + " to be " + expected);
    }

    @ParameterizedTest(name = "[{index}] from={0} → throws {2}")
    @MethodSource("invalidInputProvider")
    @DisplayName("Invalid inputs throw the expected exception")
    void toFloat_InvalidInputs_ThrowException(Object from, Converter conv, Class<? extends Throwable> expectedException) {
        // WHEN / THEN
        assertThrows(expectedException, () -> BooleanConversions.toFloat(from, conv), () -> "Expected " + expectedException.getSimpleName() + " for input: " + from);
    }
}
