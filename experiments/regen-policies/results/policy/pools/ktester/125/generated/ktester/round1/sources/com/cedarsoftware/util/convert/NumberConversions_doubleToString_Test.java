package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.stream.Stream;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.reset;

@ExtendWith(MockitoExtension.class)
class NumberConversions_doubleToString_Test {

    /**
     * A mock Converter – the method under test does not call any of its methods.
     */
    @Mock
    private static Converter mockConverter;

    /**
     * Holds a reference to the mock for convenience in the test methods.
     */
    private static Converter converter;

    @BeforeAll
    static void setupBeforeAll() {
        // The @Mock field is static, so Mockito injects the mock after the class
        // is loaded.  We assign it to a non‑final variable that the tests will use.
        converter = mockConverter;
    }

    @BeforeEach
    void setUp() {
        // Assign the injected mock to the field used by the tests.
        converter = mockConverter;
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the mock to avoid any accidental interaction history leaking
        // between tests (even though we do not verify any interactions).
        // This is a defensive practice.
        org.mockito.Mockito.reset(converter);
        // Reset the mock so that interaction history does not leak between tests.
        reset(converter);
    }

    private static Stream<Arguments> successfulConversionProvider() {
        return Stream.of(// Zero double value
        Arguments.of("Zero double value", Double.valueOf(0.0), "0"), // Positive non‑zero double
        Arguments.of("Positive non‑zero double", Double.valueOf(42.5), "42.5"), // Negative non‑zero double
        Arguments.of("Negative non‑zero double", Double.valueOf(-3.14), "-3.14"), // Maximum double value
        Arguments.of("Maximum double value", Double.valueOf(Double.MAX_VALUE), Double.toString(Double.MAX_VALUE)), // Minimum positive double value (subnormal)
        Arguments.of("Minimum positive double value (subnormal)", Double.valueOf(Double.MIN_VALUE), Double.toString(Double.MIN_VALUE)), // NaN double value
        Arguments.of("NaN double value", Double.valueOf(Double.NaN), "NaN"), // Positive infinity
        Arguments.of("Positive infinity", Double.valueOf(Double.POSITIVE_INFINITY), "Infinity"), // Negative infinity
        Arguments.of("Negative infinity", Double.valueOf(Double.NEGATIVE_INFINITY), "-Infinity"), // Non‑null converter is ignored
        Arguments.of("Non‑null converter is ignored", Double.valueOf(7.0), "7.0"));
    }

    private static Stream<Arguments> exceptionConversionProvider() {
        return Stream.of(// Non‑Double numeric type (Integer)
        Arguments.of("Non‑Double numeric type (Integer)", Integer.valueOf(5), ClassCastException.class), // Null input object
        Arguments.of("Null input object", null, NullPointerException.class), // Non‑Double numeric type (Float)
        Arguments.of("Non‑Double numeric type (Float)", Float.valueOf(3.14f), ClassCastException.class), // Non‑Double numeric type (Long)
        Arguments.of("Non‑Double numeric type (Long)", Long.valueOf(1234567890123L), ClassCastException.class), // Non‑Double numeric type (Short)
        Arguments.of("Non‑Double numeric type (Short)", Short.valueOf((short) 12), ClassCastException.class), // Non‑Double numeric type (Byte)
        Arguments.of("Non‑Double numeric type (Byte)", Byte.valueOf((byte) 7), ClassCastException.class), // Non‑Double numeric type (BigDecimal)
        Arguments.of("Non‑Double numeric type (BigDecimal)", new BigDecimal("123.45"), ClassCastException.class), // Non‑Double numeric type (BigInteger)
        Arguments.of("Non‑Double numeric type (BigInteger)", new BigInteger("12345"), ClassCastException.class), // Non‑numeric object (String)
        Arguments.of("Non‑numeric object (String)", "some text", ClassCastException.class), // Non‑numeric object (custom class)
        Arguments.of("Non‑numeric object (custom class)", new Object(), ClassCastException.class), // Array of Double objects
        Arguments.of("Array of Double objects", new Double[] { 1.0, 2.0 }, ClassCastException.class));
    }

    @Test
    @DisplayName("doubleToString returns \"0\" for a zero Double")
    void returnsZeroStringWhenValueIsZero() {
        // GIVEN
        Double zero = 0.0d;
        // WHEN
        String result = NumberConversions.doubleToString(zero, converter);
        // THEN
        assertEquals("0", result, "Expected literal \"0\" for a zero double value");
        verifyNoInteractions(converter);
    }

    @Test
    @DisplayName("doubleToString returns the object's toString() for non‑zero values")
    void returnsToStringForNonZero() {
        // GIVEN
        Double value = 12.34d;
        // WHEN
        String result = NumberConversions.doubleToString(value, converter);
        // THEN
        assertEquals(value.toString(), result, "Expected the original object's toString() for non‑zero values");
        verifyNoInteractions(converter);
    }

    @Test
    @DisplayName("doubleToString works with primitive double autoboxed to Double")
    void worksWithAutoboxedPrimitive() {
        // GIVEN
        double primitive = -5.0d;
        // autoboxed
        Double boxed = primitive;
        // WHEN
        String result = NumberConversions.doubleToString(boxed, converter);
        // THEN
        assertEquals(boxed.toString(), result, "Autoboxed primitive double should behave like a regular Double");
        verifyNoInteractions(converter);
    }

    @Test
    @DisplayName("doubleToString throws ClassCastException for non‑Double objects")
    void throwsClassCastExceptionForInvalidType() {
        // GIVEN
        String notADouble = "not a double";
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> NumberConversions.doubleToString(notADouble, converter), "Casting a non‑Double object to double should throw ClassCastException");
        verifyNoInteractions(converter);
    }

    /**
     * Successful conversions – the method should return the expected string.
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("successfulConversionProvider")
    void successfulConversions(String description, Object from, String expected) {
        // WHEN
        String result = NumberConversions.doubleToString(from, converter);
        // THEN
        assertEquals(expected, result, description);
        verifyNoInteractions(converter);
    }

    /**
     * Conversions that are expected to throw an exception.
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("exceptionConversionProvider")
    void exceptionConversions(String description, Object from, Class<? extends Throwable> exceptionClass) {
        // WHEN / THEN
        assertThrows(exceptionClass, () -> NumberConversions.doubleToString(from, converter), description);
        verifyNoInteractions(converter);
    }
}
