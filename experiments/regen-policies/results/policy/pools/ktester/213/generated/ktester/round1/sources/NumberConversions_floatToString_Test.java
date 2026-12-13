package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class NumberConversions_floatToString_Test {

    /**
     * Shared Converter instance used by all tests.
     */
    private static Converter converter;

    @BeforeAll
    static void setupBeforeAll() {
        // The Converter class requires a ConverterOptions instance.
        // Using the default constructor of ConverterOptions provides the standard configuration.
//         converter = new Converter(new ConverterOptions());
    }

    @AfterAll
    static void teardownAfterAll() {
        // Release the static reference.
        converter = null;
    }

    private static Stream<Arguments> zeroHandlingProvider() {
        return Stream.of(Arguments.of("Float zero should be converted to the string \"0\"", 0.0f, "0"), Arguments.of("Negative zero is considered equal to 0.0f, so the method returns \"0\"", -0.0f, "0"));
    }

    private static Stream<Arguments> nonZeroHandlingProvider() {
        return Stream.of(Arguments.of("A positive non‑zero float should be converted using its toString representation.", 1.0f, Float.valueOf(1.0f).toString()), Arguments.of("A negative non‑zero float should be converted using its toString representation.", -123.456f, Float.valueOf(-123.456f).toString()), Arguments.of("The largest finite float value should be converted to its exact string form.", Float.MAX_VALUE, Float.toString(Float.MAX_VALUE)), Arguments.of("The smallest positive non‑zero float (denormalized) should be converted to its string representation.", Float.MIN_VALUE, Float.toString(Float.MIN_VALUE)));
    }

    private static Stream<Arguments> specialFloatValuesProvider() {
        return Stream.of(Arguments.of("Positive infinity should be returned as the string \"Infinity\".", Float.POSITIVE_INFINITY, "Infinity"), Arguments.of("Negative infinity should be returned as the string \"-Infinity\".", Float.NEGATIVE_INFINITY, "-Infinity"), Arguments.of("NaN should be returned as the string \"NaN\".", Float.NaN, "NaN"));
    }

    private static Stream<Arguments> classCastExceptionProvider() {
        return Stream.of(Arguments.of("Passing a Double object cannot be cast to float and should throw ClassCastException.", Double.valueOf(1.0)), Arguments.of("Passing a String object cannot be cast to float and should throw ClassCastException.", "1.0"), Arguments.of("Passing an Integer object cannot be cast to float and should throw ClassCastException.", Integer.valueOf(42)), Arguments.of("Passing a Long object cannot be cast to float and should throw ClassCastException.", Long.valueOf(123456789L)), Arguments.of("Passing a Short object cannot be cast to float and should throw ClassCastException.", Short.valueOf((short) 7)), Arguments.of("Passing a Byte object cannot be cast to float and should throw ClassCastException.", Byte.valueOf((byte) 3)), Arguments.of("Passing a Boolean object cannot be cast to float and should throw ClassCastException.", Boolean.TRUE), Arguments.of("Passing a plain Object instance cannot be cast to float and should throw ClassCastException.", new Object()), Arguments.of("Passing a BigDecimal cannot be cast to float and should throw ClassCastException.", new BigDecimal("1.23")), Arguments.of("Passing a BigInteger cannot be cast to float and should throw ClassCastException.", new BigInteger("12345678901234567890")));
    }

    @Test
    void floatZeroIsConvertedToStringZero() {
        Float zero = 0.0f;
        String result = NumberConversions.floatToString(zero, converter);
        assertEquals("0", result, "Zero float should be converted to the literal string \"0\"");
    }

    @Test
    void nonZeroFloatIsConvertedUsingToString() {
        Float value = 1.23f;
        String result = NumberConversions.floatToString(value, converter);
        assertEquals(value.toString(), result, "Non‑zero float should be converted by delegating to its toString() implementation");
    }

    @Test
    void negativeFloatIsConvertedUsingToString() {
        Float value = -45.6f;
        String result = NumberConversions.floatToString(value, converter);
        assertEquals(value.toString(), result, "Negative float should be converted by delegating to its toString() implementation");
    }

    @Test
    void floatNaNIsConvertedUsingToString() {
        Float value = Float.NaN;
        String result = NumberConversions.floatToString(value, converter);
        assertEquals(value.toString(), result, "NaN float should be converted by delegating to its toString() implementation");
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("zeroHandlingProvider")
    void zeroHandling(String description, Object from, String expected) {
        String result = NumberConversions.floatToString(from, converter);
        assertEquals(expected, result, description);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("nonZeroHandlingProvider")
    void nonZeroHandling(String description, Object from, String expected) {
        String result = NumberConversions.floatToString(from, converter);
        assertEquals(expected, result, description);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("specialFloatValuesProvider")
    void specialFloatValues(String description, Object from, String expected) {
        String result = NumberConversions.floatToString(from, converter);
        assertEquals(expected, result, description);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("classCastExceptionProvider")
    void shouldThrowClassCastException(String description, Object from) {
        assertThrows(ClassCastException.class, () -> NumberConversions.floatToString(from, converter), description);
    }

    @Test
    void nullFromShouldThrowNullPointerException() {
        // The cast triggers unboxing of a null reference, which results in NPE.
        assertThrows(NullPointerException.class, () -> NumberConversions.floatToString(null, converter), "A null 'from' argument leads to unboxing a null reference, causing NullPointerException.");
    }
}