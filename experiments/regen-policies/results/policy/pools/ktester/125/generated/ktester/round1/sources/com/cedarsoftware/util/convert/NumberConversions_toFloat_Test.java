package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.math.BigDecimal;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
class NumberConversions_toFloat_Test {

    /**
     * Shared {@link Converter} instance used by all tests.
     */
    private static Converter converter;

    @BeforeAll
    static void setupBeforeAll() {
        // The Converter now requires a ConverterOptions instance.
//         converter = new Converter(new ConverterOptions());
    }

    @AfterAll
    static void teardownAfterAll() {
        // Release the shared reference.
        converter = null;
    }

    /**
     * Supplies the valid conversion test data.
     *
     * <p>Each {@link Arguments} entry contains:
     * <ul>
     *   <li>the source object (different {@link Number} subclasses)</li>
     *   <li>a {@link Converter} instance (or {@code null})</li>
     *   <li>the expected {@code float} result</li>
     * </ul>
     */
//     private static Stream<org.junit.jupiter.params.provider.Arguments> validNumberProvider() {
//         return Stream.of(// Integer → float
//         arguments(Integer.valueOf(42), null, 42.0f), // Long → float (possible precision loss, acceptable delta is larger)
//         arguments(Long.valueOf(1234567890123L), null, 1234567890123.0f), // Double → float (truncation)
//         arguments(Double.valueOf(3.14), null, 3.14f), // BigDecimal → float
//         arguments(new BigDecimal("123.456"), null, 123.456f), // Float (autoboxed) → float
//         arguments(Float.valueOf(1.23f), null, 1.23f), // Short → float
//         arguments(Short.valueOf((short) 5), null, 5.0f), // Byte → float
//         arguments(Byte.valueOf((byte) -2), null, -2.0f), // Float with a non‑null Converter (method ignores it)
//         arguments(Float.valueOf(7.89f), new Converter(new ConverterOptions()), 7.89f));
//     }

    /**
     * Supplies the exceptional test data.
     */
    private static Stream<org.junit.jupiter.params.provider.Arguments> exceptionProvider() {
        return Stream.of(// Null source → NullPointerException (floatValue() on null)
        arguments(null, null, NullPointerException.class), // String (non‑Number) → ClassCastException
        arguments("not a number", null, ClassCastException.class), // Boolean (non‑Number) → ClassCastException
        arguments(Boolean.TRUE, null, ClassCastException.class));
    }

    @Test
    @DisplayName("toFloat converts Integer correctly")
    void toFloat_convertsInteger() {
        Integer source = 42;
        float result = NumberConversions.toFloat(source, converter);
        assertEquals(42.0f, result, 0.00001f);
    }

    @Test
    @DisplayName("toFloat converts Double correctly")
    void toFloat_convertsDouble() {
        Double source = 3.14159;
        float result = NumberConversions.toFloat(source, converter);
        assertEquals(3.14159f, result, 0.00001f);
    }

    @Test
    @DisplayName("toFloat converts BigDecimal correctly")
    void toFloat_convertsBigDecimal() {
        BigDecimal source = new BigDecimal("123.456");
        float result = NumberConversions.toFloat(source, converter);
        assertEquals(123.456f, result, 0.0001f);
    }

    @Test
    @DisplayName("toFloat converts Float (already a float) correctly")
    void toFloat_convertsFloat() {
        Float source = 7.89f;
        float result = NumberConversions.toFloat(source, converter);
        assertEquals(7.89f, result, 0.00001f);
    }

    @Test
    @DisplayName("toFloat converts Long correctly")
    void toFloat_convertsLong() {
        Long source = 123456789L;
        float result = NumberConversions.toFloat(source, converter);
        // allow a larger delta for large values
        assertEquals(123456789.0f, result, 0.1f);
    }

    @Test
    @DisplayName("toFloat throws NullPointerException for null source")
    void toFloat_nullSource_throwsNPE() {
        assertThrows(NullPointerException.class, () -> NumberConversions.toFloat(null, converter));
    }

    @Test
    @DisplayName("toFloat throws ClassCastException for non‑Number source")
    void toFloat_nonNumberSource_throwsClassCastException() {
        String source = "not a number";
        assertThrows(ClassCastException.class, () -> NumberConversions.toFloat(source, converter));
    }

    /**
     * Verifies that {@code NumberConversions.toFloat} returns the expected
     * {@code float} value for a variety of {@link Number} implementations.
     *
     * @param from     the source object to convert
     * @param conv     the {@link Converter} to pass (may be {@code null})
     * @param expected the expected primitive {@code float} result
     */
    @ParameterizedTest(name = "[{index}] convert {0} (type: {0.getClass().getSimpleName()}) → {2}")
    @MethodSource("validNumberProvider")
    void toFloat_validConversions(Object from, Converter conv, float expected) {
        // Act
        float result = NumberConversions.toFloat(from, conv);
        // Assert – use a small delta for floating‑point comparison
        assertEquals(expected, result, 0.00001f, () -> "Conversion of " + from + " did not match expected value");
    }

    /**
     * Verifies that the method throws the expected exception for invalid
     * inputs (e.g., {@code null} or non‑{@link Number} objects).
     *
     * @param from          the source object to convert
     * @param conv          the {@link Converter} to pass (may be {@code null})
     * @param exceptionType the expected exception class
     */
    @ParameterizedTest(name = "[{index}] from={0} → throws {2.simpleName}")
    @MethodSource("exceptionProvider")
    void toFloat_exceptions(Object from, Converter conv, Class<? extends Throwable> exceptionType) {
        assertThrows(exceptionType, () -> NumberConversions.toFloat(from, conv), () -> "Expected " + exceptionType.getSimpleName() + " for input: " + from);
    }
}