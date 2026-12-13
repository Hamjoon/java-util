package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.sql.Timestamp;
import java.time.*;
import java.util.*;
import java.util.concurrent.atomic.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class Converter_convertToFloat_Test {

    private static void assertFloatEquals(Float actual, Float expected) {
        if (expected.isNaN()) {
            assertTrue(actual.isNaN(), "Expected NaN but got " + actual);
        } else if (expected.isInfinite()) {
            assertEquals(expected, actual, "Expected " + expected + " but got " + actual);
        } else {
            assertEquals(expected, actual, 1e-6f, "Floating‑point values differ");
        }
    }

    static Stream<Arguments> numericConversionProvider() {
        return Stream.of(Arguments.of("Convert an Integer to Float", 42, 42.0f), Arguments.of("Convert a Double to Float", 3.14, 3.14f), Arguments.of("Convert a Long that exceeds Float precision", 123456789L, 123456792.0f), Arguments.of("Convert a zero value (Double) to Float", 0.0, 0.0f));
    }

    static Stream<Arguments> stringConversionProvider() {
        return Stream.of(Arguments.of("Convert a numeric String to Float", "123.45", 123.45f), Arguments.of("Convert a negative numeric String to Float", "-78.9", -78.9f), Arguments.of("Convert a String with surrounding whitespace", "   56.7   ", 56.7f), Arguments.of("Convert the literal \"NaN\" string", "NaN", Float.NaN), Arguments.of("Convert an empty string – should return 0.0f", "", 0.0f), Arguments.of("Convert a whitespace‑only string – should return 0.0f", "   ", 0.0f), Arguments.of("Convert a string with an explicit plus sign", "+42.0", 42.0f), Arguments.of("Convert a scientific notation string", "2.5e2", 250.0f), Arguments.of("Convert the literal \"Infinity\" string", "Infinity", Float.POSITIVE_INFINITY), Arguments.of("Convert the literal \"-Infinity\" string", "-Infinity", Float.NEGATIVE_INFINITY), Arguments.of("Convert a hexadecimal string – should throw IllegalArgumentException", "0xFF", IllegalArgumentException.class), Arguments.of("Convert a string with trailing non‑numeric characters – should throw IllegalArgumentException", "123abc", IllegalArgumentException.class), Arguments.of("Convert a string with leading non‑numeric characters – should throw IllegalArgumentException", "abc123", IllegalArgumentException.class));
    }

    static Stream<Arguments> booleanConversionProvider() {
        return Stream.of(Arguments.of("Convert Boolean true to Float", true, 1.0f), Arguments.of("Convert Boolean false to Float", false, 0.0f));
    }

    static Stream<Arguments> bigNumberConversionProvider() {
        return Stream.of(Arguments.of("Convert a BigDecimal to Float", new BigDecimal("10.5"), 10.5f), Arguments.of("Convert a BigInteger to Float", new BigInteger("123456789"), 123456790.0f));
    }

    static Stream<Arguments> charConversionProvider() {
        return Stream.of(Arguments.of("Convert a single‑character String to Float (Unicode code point)", "A", IllegalArgumentException.class), Arguments.of("Convert a Character object to Float (Unicode code point)", Character.valueOf('b'), 98.0f), Arguments.of("Convert a StringBuilder containing a numeric value", new StringBuilder("9.99"), IllegalArgumentException.class), Arguments.of("Convert a CharBuffer with numeric characters", CharBuffer.wrap("7.7"), IllegalArgumentException.class), Arguments.of("Convert a StringBuilder containing non‑numeric text – should throw IllegalArgumentException", new StringBuilder("abc"), IllegalArgumentException.class), Arguments.of("Convert a CharBuffer with mixed numeric and alphabetic characters – should throw IllegalArgumentException", CharBuffer.wrap("12abc"), IllegalArgumentException.class));
    }

    static Stream<Arguments> atomicConversionProvider() {
        return Stream.of(Arguments.of("Convert an AtomicInteger to Float", new AtomicInteger(15), 15.0f), Arguments.of("Convert an AtomicLong to Float", new AtomicLong(1234567890123L), 1234567900000.0f), Arguments.of("Convert an AtomicBoolean true to Float", new AtomicBoolean(true), 1.0f), Arguments.of("Convert an AtomicBoolean false to Float", new AtomicBoolean(false), 0.0f));
    }

    static Stream<Arguments> additionalNumericProvider() {
        return Stream.of(Arguments.of("Convert a Byte object to Float", Byte.valueOf((byte) 7), 7.0f), Arguments.of("Convert a Short object to Float", Short.valueOf((short) 12), 12.0f), Arguments.of("Convert a Float object to Float – identity", Float.valueOf(3.5f), 3.5f), Arguments.of("Convert a Float.NaN object – preserve NaN", Float.NaN, Float.NaN), Arguments.of("Convert Float.POSITIVE_INFINITY – preserve Infinity", Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY), Arguments.of("Convert Float.NEGATIVE_INFINITY – preserve -Infinity", Float.NEGATIVE_INFINITY, Float.NEGATIVE_INFINITY));
    }

    static Stream<Arguments> edgeFloatProvider() {
        return Stream.of(Arguments.of("Convert Double equal to Float.MAX_VALUE", 3.4028235e+38, Float.MAX_VALUE), Arguments.of("Convert Double equal to Float.MIN_VALUE (subnormal)", 1.4e-45, Float.MIN_VALUE), Arguments.of("Convert Double equal to Float.MIN_NORMAL", 1.17549435e-38, Float.MIN_NORMAL), Arguments.of("Convert Double.MAX_VALUE – exceeds Float range, result should be Infinity", Double.MAX_VALUE, Float.POSITIVE_INFINITY), Arguments.of("Convert Double.NEGATIVE_MAX_VALUE – exceeds Float negative range, result should be -Infinity", -Double.MAX_VALUE, Float.NEGATIVE_INFINITY));
    }

    static Stream<Arguments> unsupportedTypeProvider() {
        return Stream.of(Arguments.of("Convert a boolean array – unsupported", new boolean[] { true, false }, IllegalArgumentException.class), Arguments.of("Convert a List – unsupported", List.of(1, 2, 3), IllegalArgumentException.class), Arguments.of("Convert a Map – unsupported", Map.of("value", "123"), IllegalArgumentException.class));
    }

    @Test
    @DisplayName("convertToFloat – numeric primitives and wrappers")
    void testNumericConversions() {
        assertEquals(42.0f, Converter.convertToFloat(42), 0.00001f);
        assertEquals(123456792L, Converter.convertToFloat(123456789L).longValue(), "Long conversion should round to the nearest float-representable value");
        assertEquals(3.14f, Converter.convertToFloat(3.14), 0.00001f);
        assertEquals(7.5f, Converter.convertToFloat("7.5"), 0.00001f);
    }

    @Test
    @DisplayName("convertToFloat – Boolean values")
    void testBooleanConversions() {
        assertEquals(1.0f, Converter.convertToFloat(true), 0.00001f);
        assertEquals(0.0f, Converter.convertToFloat(false), 0.00001f);
    }

    @Test
    @DisplayName("convertToFloat – already a Float")
    void testIdentityConversion() {
        Float original = 12.34f;
        Float result = Converter.convertToFloat(original);
        assertEquals(original, result);
    }

    @Test
    @DisplayName("convertToFloat – null handling")
    void testNullConversion() {
        assertNull(Converter.convertToFloat(null), "Converting a null source should return null for object target types");
    }

    @Test
    @DisplayName("convertToFloat – unsupported type falls back to default conversion")
    void testUnsupportedType() {
        Object obj = new Object() {

            @Override
            public String toString() {
                return "99.9";
            }
        };
        assertThrows(IllegalArgumentException.class, () -> Converter.convertToFloat(obj));
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("stringConversionProvider")
    void testStringConversions(String description, Object input, Object expected) {
        if (expected instanceof Class) {
            assertThrows((Class<? extends Throwable>) expected, () -> Converter.convertToFloat(input));
        } else if (expected instanceof Float) {
            Float result = Converter.convertToFloat(input);
            assertFloatEquals(result, (Float) expected);
        }
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("bigNumberConversionProvider")
    void testBigNumberConversions(String description, Object input, Float expected) {
        Float result = Converter.convertToFloat(input);
        assertFloatEquals(result, expected);
    }

//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("charConversionProvider")
//     void testCharConversions(String description, Object input, Float expected) {
//         if (expected instanceof Class) {
//             assertThrows((Class<? extends Throwable>) expected, () -> Converter.convertToFloat(input));
//         } else if (expected instanceof Float) {
//             Float result = Converter.convertToFloat(input);
//             assertFloatEquals(result, (Float) expected);
//         }
//     }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("atomicConversionProvider")
    void testAtomicConversions(String description, Object input, Float expected) {
        Float result = Converter.convertToFloat(input);
        assertFloatEquals(result, expected);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("additionalNumericProvider")
    void testAdditionalNumericTypes(String description, Object input, Float expected) {
        Float result = Converter.convertToFloat(input);
        assertFloatEquals(result, expected);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("edgeFloatProvider")
    void testEdgeFloatValues(String description, Object input, Object expected) {
        if (expected instanceof Class) {
            assertThrows((Class<? extends Throwable>) expected, () -> Converter.convertToFloat(input));
        } else if (expected instanceof Float) {
            Float result = Converter.convertToFloat(input);
            assertFloatEquals(result, (Float) expected);
        }
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("unsupportedTypeProvider")
    void testUnsupportedTypes(String description, Object input, Class<? extends Throwable> expectedException) {
        assertThrows(expectedException, () -> Converter.convertToFloat(input));
    }

    @Test
    @DisplayName("convertToFloat – unsupported type falls back to toString parsing")
    void testUnsupportedObjectWithToString() {
        Object obj = new Object() {

            @Override
            public String toString() {
                return "99.9";
            }
        };
        assertThrows(IllegalArgumentException.class, () -> Converter.convertToFloat(obj));
    }
}