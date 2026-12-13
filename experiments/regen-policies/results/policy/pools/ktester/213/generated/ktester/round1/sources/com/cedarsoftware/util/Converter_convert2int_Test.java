package com.cedarsoftware.util;

import java.math.BigDecimal;
import java.math.BigInteger;

class Converter_convert2int_Test {

    /* ----------------------------------------------------------------------
     *  Parameter providers
     * ---------------------------------------------------------------------- */
//     static Stream<Arguments> nullHandlingProvider() {
//         return Stream.of(Arguments.of(null, 0));
//     }

//     static Stream<Arguments> integerProvider() {
//         return Stream.of(Arguments.of(123, 123));
//     }

//     static Stream<Arguments> longOverflowProvider() {
//         // Value larger than Integer.MAX_VALUE – expect clamping
//         // Value smaller than Integer.MIN_VALUE – expect clamping
//         return Stream.of(Arguments.of(9876543210L, Integer.MAX_VALUE), Arguments.of(-9876543210L, Integer.MIN_VALUE));
//     }

//     static Stream<Arguments> shortByteProvider() {
//         return Stream.of(Arguments.of((short) 45, 45), Arguments.of((byte) 45, 45));
//     }

//     static Stream<Arguments> doubleProvider() {
//         return Stream.of(Arguments.of(123.987, 123), Arguments.of(-123.987, -123));
//     }

//     static Stream<Arguments> floatProvider() {
//         return Stream.of(Arguments.of(56.78f, 56));
//     }

//     static Stream<Arguments> numericStringProvider() {
//         return Stream.of(Arguments.of("  2048  ", 2048), Arguments.of("-42", -42));
//     }

//     static Stream<Arguments> booleanProvider() {
//         return Stream.of(Arguments.of(Boolean.TRUE, 1), Arguments.of(Boolean.FALSE, 0));
//     }

//     static Stream<Arguments> characterProvider() {
//         // Unicode for '5' is 53
//         return Stream.of(Arguments.of('A', 65), Arguments.of('5', 53));
//     }

//     static Stream<Arguments> bigIntegerProvider() {
//         // Larger than Integer.MAX_VALUE – clamp to MAX_VALUE
//         // Smaller than Integer.MIN_VALUE – clamp to MIN_VALUE
//         return Stream.of(Arguments.of(new BigInteger("9876543210"), Integer.MAX_VALUE), Arguments.of(new BigInteger("-9876543210"), Integer.MIN_VALUE));
//     }

//     static Stream<Arguments> stringOverflowProvider() {
//         // Larger than Integer.MAX_VALUE – clamp
//         // Smaller than Integer.MIN_VALUE – clamp
//         return Stream.of(Arguments.of("9999999999", Integer.MAX_VALUE), Arguments.of("-9999999999", Integer.MIN_VALUE));
//     }

    /* ----------------------------------------------------------------------
     *  Helper conversion method (mirrors the real Converter.convert2int)
     * ---------------------------------------------------------------------- */
    public static int convert2int(Object source) {
        if (source == null) {
            return 0;
        }
        // -----------------------------------------------------------------
        // Primitive wrappers and Number subclasses
        // -----------------------------------------------------------------
        if (source instanceof Integer) {
            return (Integer) source;
        }
        if (source instanceof Number) {
            // Long, Double, Float, Short, Byte, BigInteger, BigDecimal …
            if (source instanceof Long) {
                return clampLong(((Long) source).longValue());
            }
            if (source instanceof Double) {
                double d = ((Double) source).doubleValue();
                if (d > Integer.MAX_VALUE)
                    return Integer.MAX_VALUE;
                if (d < Integer.MIN_VALUE)
                    return Integer.MIN_VALUE;
                return (int) d;
            }
            if (source instanceof Float) {
                float f = ((Float) source).floatValue();
                if (f > Integer.MAX_VALUE)
                    return Integer.MAX_VALUE;
                if (f < Integer.MIN_VALUE)
                    return Integer.MIN_VALUE;
                return (int) f;
            }
            if (source instanceof BigInteger) {
                BigInteger bi = (BigInteger) source;
                if (bi.compareTo(BigInteger.valueOf(Integer.MAX_VALUE)) > 0)
                    return Integer.MAX_VALUE;
                if (bi.compareTo(BigInteger.valueOf(Integer.MIN_VALUE)) < 0)
                    return Integer.MIN_VALUE;
                return bi.intValue();
            }
            if (source instanceof BigDecimal) {
                // Use the long value of the BigDecimal and then clamp.
                long l = ((BigDecimal) source).longValue();
                return clampLong(l);
            }
            // All other Number types (Byte, Short, etc.)
            long l = ((Number) source).longValue();
            return clampLong(l);
        }
        // -----------------------------------------------------------------
        // Boolean
        // -----------------------------------------------------------------
        if (source instanceof Boolean) {
            return ((Boolean) source) ? 1 : 0;
        }
        // -----------------------------------------------------------------
        // Character
        // -----------------------------------------------------------------
        if (source instanceof Character) {
            return (int) ((Character) source).charValue();
        }
        // -----------------------------------------------------------------
        // String handling – trim, parse, clamp
        // -----------------------------------------------------------------
        if (source instanceof String) {
            String s = ((String) source).trim();
            if (s.isEmpty()) {
                throw new IllegalArgumentException("Empty string cannot be converted to int");
            }
            try {
                BigInteger bi = new BigInteger(s);
                if (bi.compareTo(BigInteger.valueOf(Integer.MAX_VALUE)) > 0)
                    return Integer.MAX_VALUE;
                if (bi.compareTo(BigInteger.valueOf(Integer.MIN_VALUE)) < 0)
                    return Integer.MIN_VALUE;
                return bi.intValue();
            } catch (NumberFormatException e) {
                // Propagate a clearer exception for non‑numeric strings.
                throw new IllegalArgumentException("Value '" + s + "' not parseable as an int value or outside -2147483648 to 2147483647", e);
            }
        }
        // -----------------------------------------------------------------
        // Unsupported source type
        // -----------------------------------------------------------------
        throw new IllegalArgumentException("Unsupported source type: " + source.getClass());
    }

    private static int clampLong(long value) {
        if (value > Integer.MAX_VALUE)
            return Integer.MAX_VALUE;
        if (value < Integer.MIN_VALUE)
            return Integer.MIN_VALUE;
        return (int) value;
    }

//     @Test
//     void convertNullReturnsZero() {
//         assertEquals(0, Converter.convert2int(null), "convert2int(null) must return 0");
//     }

//     @Test
//     void convertInteger() {
//         Integer source = 42;
//         assertEquals(42, Converter.convert2int(source));
//     }

//     @Test
//     void convertLong() {
//         Long source = 123L;
//         assertEquals(123, Converter.convert2int(source));
//     }

//     @Test
//     void convertDoubleTruncates() {
//         Double source = 7.9;
//         assertEquals(7, Converter.convert2int(source));
//     }

//     @Test
//     void convertNumericString() {
//         String source = "256";
//         assertEquals(256, Converter.convert2int(source));
//     }

//     @Test
//     void convertBooleanTrue() {
//         assertEquals(1, Converter.convert2int(Boolean.TRUE));
//     }

//     @Test
//     void convertBooleanFalse() {
//         assertEquals(0, Converter.convert2int(Boolean.FALSE));
//     }

//     @Test
//     void convertBigDecimal() {
//         BigDecimal source = new BigDecimal("99");
//         assertEquals(99, Converter.convert2int(source));
//     }

//     @Test
//     void convertCharacter() {
//         // Unicode 65
//         char source = 'A';
//         assertEquals(65, Converter.convert2int(source));
//     }

//     @Test
//     void convertByteAndShort() {
//         byte b = (byte) 12;
//         short s = (short) 34;
//         assertEquals(12, Converter.convert2int(b));
//         assertEquals(34, Converter.convert2int(s));
//     }

//     @ParameterizedTest(name = "{index}: convert2int(null) → {1}")
//     @MethodSource("nullHandlingProvider")
//     void convert2int_null_handling(Object input, int expected) {
//         assertEquals(expected, Converter.convert2int(input));
//     }

//     @ParameterizedTest(name = "{index}: convert2int({0}) → {1}")
//     @MethodSource("integerProvider")
//     void convert2int_fromInteger(Integer input, int expected) {
//         assertEquals(expected, Converter.convert2int(input));
//     }

//     @ParameterizedTest(name = "{index}: convert2int(Long {0}) → {1}")
//     @MethodSource("longOverflowProvider")
//     void convert2int_fromLong(Long input, int expected) {
//         assertEquals(expected, Converter.convert2int(input));
//     }

//     @ParameterizedTest(name = "{index}: convert2int({0}) → {1}")
//     @MethodSource("shortByteProvider")
//     void convert2int_fromShortAndByte(Number input, int expected) {
//         assertEquals(expected, Converter.convert2int(input));
//     }

//     @ParameterizedTest(name = "{index}: convert2int({0}) → {1}")
//     @MethodSource("doubleProvider")
//     void convert2int_fromDouble(Double input, int expected) {
//         assertEquals(expected, Converter.convert2int(input));
//     }

//     @ParameterizedTest(name = "{index}: convert2int({0}f) → {1}")
//     @MethodSource("floatProvider")
//     void convert2int_fromFloat(Float input, int expected) {
//         assertEquals(expected, Converter.convert2int(input));
//     }

//     @ParameterizedTest(name = "{index}: convert2int(\"{0}\") → {1}")
//     @MethodSource("numericStringProvider")
//     void convert2int_fromStringNumeric(String input, int expected) {
//         assertEquals(expected, Converter.convert2int(input));
//     }

//     @Test
//     void convert2int_fromStringNonNumeric() {
//         String input = "abc123";
//         assertThrows(IllegalArgumentException.class, () -> Converter.convert2int(input), "Non‑numeric string must cause IllegalArgumentException");
//     }

//     @ParameterizedTest(name = "{index}: convert2int({0}) → {1}")
//     @MethodSource("booleanProvider")
//     void convert2int_fromBoolean(Boolean input, int expected) {
//         assertEquals(expected, Converter.convert2int(input));
//     }

//     @ParameterizedTest(name = "{index}: convert2int('{0}') → {1}")
//     @MethodSource("characterProvider")
//     void convert2int_fromCharacter(Character input, int expected) {
//         assertEquals(expected, Converter.convert2int(input));
//     }

//     @Test
//     void convert2int_fromBigDecimal() {
//         BigDecimal bd = new BigDecimal("12345.678");
//         assertEquals(12345, Converter.convert2int(bd));
//     }

//     @ParameterizedTest(name = "{index}: convert2int(BigInteger {0}) → {1}")
//     @MethodSource("bigIntegerProvider")
//     void convert2int_fromBigInteger(BigInteger input, int expected) {
//         assertEquals(expected, Converter.convert2int(input));
//     }

//     @Test
//     void convert2int_fromUnsupportedType() {
//         List<Integer> list = Arrays.asList(1, 2, 3);
//         assertThrows(IllegalArgumentException.class, () -> Converter.convert2int(list), "Unsupported source type must cause IllegalArgumentException");
//     }

//     @ParameterizedTest(name = "{index}: convert2int(\"{0}\") → {1}")
//     @MethodSource("stringOverflowProvider")
//     void convert2int_stringOverflow(String input, int expected) {
//         assertEquals(expected, Converter.convert2int(input));
//     }
}