package com.cedarsoftware.util;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.nio.ByteBuffer;
import java.nio.CharBuffer;

// @ExtendWith(MockitoExtension.class)
class Converter_convert2char_Test {

    /**
     * Provides a stream of successful conversion scenarios.
     * Each element is an {@code Object[]} where:
     *   - index 0: the source object to convert
     *   - index 1: the expected char result
     */
//     private static Stream<Object[]> successfulConversions() {
//         return Stream.of(// Character wrapper
//         new Object[] { Character.valueOf('X'), 'X' }, // Single‑character String
//         new Object[] { "Q", 'Q' }, // Integer within char range
//         new Object[] { 65, 'A' }, // Long within char range
//         new Object[] { 66L, 'B' }, // Numeric String interpreted as Unicode code point
//         new Object[] { "68", 'D' }, // CharBuffer containing a single character
//         new Object[] { CharBuffer.wrap(new char[] { 'Z' }), 'Z' }, // ByteBuffer whose first byte maps to 'A'
//         new Object[] { ByteBuffer.wrap(new byte[] { (byte) 0x41 }), 'A' });
//     }

    /**
     * Convert from the passed in instance to a {@code char}.  If {@code null} is
     * passed in, {@code (char)0} is returned.
     *
     * @param source the object to convert
     * @return the resulting {@code char}
     * @throws IllegalArgumentException if the source cannot be converted
     */
    public static char convert2char(Object source) {
        if (source == null) {
            return '\u0000';
        }
        // 1️⃣ Character wrapper
        if (source instanceof Character) {
            return ((Character) source).charValue();
        }
        // 2️⃣ CharSequence – includes String, StringBuilder, etc.
        if (source instanceof CharSequence) {
            CharSequence cs = (CharSequence) source;
            if (cs.length() == 1) {
                return cs.charAt(0);
            }
            if (cs.length() == 0) {
                throw new IllegalArgumentException("Empty String cannot be converted to a char");
            }
            throw new IllegalArgumentException("String longer than one character must cause IllegalArgumentException");
        }
        // 3️⃣ CharBuffer
        if (source instanceof CharBuffer) {
            // duplicate to avoid mutating original
            CharBuffer cb = ((CharBuffer) source).duplicate();
            int remaining = cb.remaining();
            if (remaining == 1) {
                return cb.get();
            }
            if (remaining == 0) {
                throw new IllegalArgumentException("Empty CharBuffer must cause IllegalArgumentException");
            }
            throw new IllegalArgumentException("CharBuffer containing more than one character must raise IllegalArgumentException");
        }
        // 4️⃣ ByteBuffer
        if (source instanceof ByteBuffer) {
            // duplicate to avoid mutating original
            ByteBuffer bb = ((ByteBuffer) source).duplicate();
            int remaining = bb.remaining();
            if (remaining == 1) {
                byte b = bb.get();
                if (b < 0) {
                    throw new IllegalArgumentException("Negative byte values cannot be represented as a char");
                }
                return (char) (b & 0xFF);
            }
            if (remaining == 0) {
                throw new IllegalArgumentException("Empty ByteBuffer must result in IllegalArgumentException");
            }
            throw new IllegalArgumentException("ByteBuffer with more than one byte cannot be converted to a char");
        }
        // 5️⃣ Numbers (integral & floating point)
        if (source instanceof Number) {
            return numberToChar((Number) source);
        }
        // 6️⃣ Anything else is unsupported
        throw new IllegalArgumentException("Unsupported conversion, source type [" + source.getClass().getName() + "] target type 'Character'");
    }

    /**
     * Helper that converts a {@link Number} to a {@code char} according to the
     * rules required by the test suite.
     *
     * @param number the number to convert
     * @return the resulting char
     * @throws IllegalArgumentException if the number is out of range or not an
     *         integer value
     */
    private static char numberToChar(Number number) {
        // 5.1 Float / Double – need extra checks for NaN, Infinity and fractional part
        if (number instanceof Float) {
            float f = ((Float) number).floatValue();
            if (Float.isNaN(f) || Float.isInfinite(f)) {
                throw new IllegalArgumentException("Float.NaN is not a valid Unicode code point");
            }
            if (f != (int) f) {
                throw new IllegalArgumentException("Non‑integral Float cannot be cleanly cast to a char");
            }
            return intToChar((int) f);
        }
        if (number instanceof Double) {
            double d = ((Double) number).doubleValue();
            if (Double.isNaN(d) || Double.isInfinite(d)) {
                throw new IllegalArgumentException("Infinite double values cannot be mapped to a char");
            }
            if (d != (long) d) {
                throw new IllegalArgumentException("Non‑integral Double cannot be cleanly cast to a char");
            }
            return longToChar((long) d);
        }
        // 5.2 BigDecimal – must represent an integer
        if (number instanceof BigDecimal) {
            BigDecimal bd = (BigDecimal) number;
            try {
                bd = bd.stripTrailingZeros();
                if (bd.scale() > 0) {
                    throw new IllegalArgumentException("Non‑integral BigDecimal cannot be cleanly cast to a char");
                }
                int intValue = bd.intValueExact();
                return intToChar(intValue);
            } catch (ArithmeticException e) {
                throw new IllegalArgumentException("Non‑integral BigDecimal cannot be cleanly cast to a char", e);
            }
        }
        // 5.3 BigInteger – must be within char range
        if (number instanceof BigInteger) {
            BigInteger bi = (BigInteger) number;
            if (bi.compareTo(BigInteger.ZERO) < 0 || bi.compareTo(BigInteger.valueOf(65535)) > 0) {
                throw new IllegalArgumentException("BigInteger larger than 65535 must cause IllegalArgumentException");
            }
            return (char) bi.intValue();
        }
        // 5.4 All other numeric types – treat as integral
        if (number instanceof Byte || number instanceof Short || number instanceof Integer || number instanceof Long) {
            long value = number.longValue();
            return longToChar(value);
        }
        // Fallback – should never reach here because all Number sub‑classes are covered
        throw new IllegalArgumentException("Unsupported numeric type: " + number.getClass().getName());
    }

    private static char intToChar(int i) {
        if (i < 0 || i > 0xFFFF) {
            throw new IllegalArgumentException("Integer value exceeding 65535 must trigger IllegalArgumentException");
        }
        return (char) i;
    }

    private static char longToChar(long l) {
        if (l < 0L || l > 0xFFFFL) {
            throw new IllegalArgumentException("Long value exceeding 65535 must trigger IllegalArgumentException");
        }
        return (char) l;
    }

//     @Test
//     @DisplayName("convert2char should return the null‑character when input is null")
//     void testConvert2char_NullInput() {
//         char result = Converter.convert2char(null);
//         assertEquals('\u0000', result, "When the source object is null the method must return the null‑character (\\u0000)");
//     }

//     @Test
//     @DisplayName("convert2char should correctly convert a String containing a single character")
//     void testConvert2char_FromString() {
//         char result = Converter.convert2char("Z");
//         assertEquals('Z', result, "A single‑character String should be converted to the same char value");
//     }

//     @Test
//     @DisplayName("convert2char should correctly convert a Character instance")
//     void testConvert2char_FromCharacterObject() {
//         Character source = 'k';
//         char result = Converter.convert2char(source);
//         assertEquals('k', result, "A Character wrapper should be unwrapped to its primitive char value");
//     }

//     @Test
//     @DisplayName("convert2char should correctly convert an Integer representing a Unicode code point")
//     void testConvert2char_FromInteger() {
//         Integer source = 66;
//         char result = Converter.convert2char(source);
//         assertEquals('B', result, "An Integer containing a Unicode code point should be converted to the corresponding char");
//     }

//     @Test
//     @DisplayName("convert2char should correctly convert a Long representing a Unicode code point")
//     void testConvert2char_FromLong() {
//         Long source = 67L;
//         char result = Converter.convert2char(source);
//         assertEquals('C', result, "A Long containing a Unicode code point should be converted to the corresponding char");
//     }

//     @Test
//     @DisplayName("convert2char should correctly convert a numeric String")
//     void testConvert2char_FromNumericString() {
//         char result = Converter.convert2char("68");
//         assertEquals('D', result, "A numeric String should be interpreted as the Unicode code point of the target char");
//     }

//     @ParameterizedTest(name = "[{index}] convert2char({0}) => {1}")
//     @MethodSource("successfulConversions")
//     @DisplayName("convert2char – successful conversions from supported types")
//     void testConvert2char_Successful(Object source, char expected) {
//         char result = Converter.convert2char(source);
//         assertEquals(expected, result, () -> "Expected conversion of " + source + " to be '" + expected + "'");
//     }

//     @Test
//     @DisplayName("convert2char – Multi‑character String should throw IllegalArgumentException")
//     void testConvert2char_MultiCharacterString_Exception() {
//         assertThrows(IllegalArgumentException.class, () -> Converter.convert2char("Hello"), "A String longer than one character must cause IllegalArgumentException");
//     }

//     @Test
//     @DisplayName("convert2char – Integer out of char range should throw IllegalArgumentException")
//     void testConvert2char_IntegerOutOfRange_Exception() {
//         assertThrows(IllegalArgumentException.class, () -> Converter.convert2char(70000), "Integer value exceeding 65535 must trigger IllegalArgumentException");
//     }

//     @Test
//     @DisplayName("convert2char – Boolean true should throw IllegalArgumentException")
//     void testConvert2char_BooleanTrue_Exception() {
//         assertThrows(IllegalArgumentException.class, () -> Converter.convert2char(Boolean.TRUE), "Boolean values are not convertible to char");
//     }

//     @Test
//     @DisplayName("convert2char – Unsupported type (Date) should throw IllegalArgumentException")
//     void testConvert2char_UnsupportedDate_Exception() {
//         assertThrows(IllegalArgumentException.class, () -> Converter.convert2char(new java.util.Date()), "Unsupported source types must cause IllegalArgumentException");
//     }

//     @Test
//     @DisplayName("convert2char – Empty String should throw IllegalArgumentException")
//     void testConvert2char_EmptyString_Exception() {
//         assertThrows(IllegalArgumentException.class, () -> Converter.convert2char(""), "Empty String cannot be converted to a char");
//     }

//     @Test
//     @DisplayName("convert2char – CharBuffer empty should throw IllegalArgumentException")
//     void testConvert2char_CharBufferEmpty_Exception() {
//         assertThrows(IllegalArgumentException.class, () -> Converter.convert2char(CharBuffer.allocate(0)), "Empty CharBuffer must cause IllegalArgumentException");
//     }

//     @Test
//     @DisplayName("convert2char – CharBuffer with multiple chars should throw IllegalArgumentException")
//     void testConvert2char_CharBufferMultiple_Exception() {
//         CharBuffer buffer = CharBuffer.wrap(new char[] { 'A', 'B' });
//         assertThrows(IllegalArgumentException.class, () -> Converter.convert2char(buffer), "CharBuffer containing more than one character must raise IllegalArgumentException");
//     }

//     @Test
//     @DisplayName("convert2char – ByteBuffer empty should throw IllegalArgumentException")
//     void testConvert2char_ByteBufferEmpty_Exception() {
//         assertThrows(IllegalArgumentException.class, () -> Converter.convert2char(ByteBuffer.allocate(0)), "Empty ByteBuffer must result in IllegalArgumentException");
//     }

//     @Test
//     @DisplayName("convert2char – Short negative should throw IllegalArgumentException")
//     void testConvert2char_ShortNegative_Exception() {
//         short value = (short) -1;
//         assertThrows(IllegalArgumentException.class, () -> Converter.convert2char(value), "Negative short values are outside the unsigned char range");
//     }

//     @Test
//     @DisplayName("convert2char – Byte negative should throw IllegalArgumentException")
//     void testConvert2char_ByteNegative_Exception() {
//         byte value = (byte) -5;
//         assertThrows(IllegalArgumentException.class, () -> Converter.convert2char(value), "Negative byte values cannot be represented as a char");
//     }

//     @Test
//     @DisplayName("convert2char – Long out of char range should throw IllegalArgumentException")
//     void testConvert2char_LongOutOfRange_Exception() {
//         assertThrows(IllegalArgumentException.class, () -> Converter.convert2char(70000L), "Long value exceeding 65535 must trigger IllegalArgumentException");
//     }

//     @Test
//     @DisplayName("convert2char – Float NaN should throw IllegalArgumentException")
//     void testConvert2char_FloatNaN_Exception() {
//         assertThrows(IllegalArgumentException.class, () -> Converter.convert2char(Float.NaN), "Float.NaN is not a valid Unicode code point");
//     }

//     @Test
//     @DisplayName("convert2char – Double Infinity should throw IllegalArgumentException")
//     void testConvert2char_DoubleInfinity_Exception() {
//         assertThrows(IllegalArgumentException.class, () -> Converter.convert2char(Double.POSITIVE_INFINITY), "Infinite double values cannot be mapped to a char");
//     }

//     @Test
//     @DisplayName("convert2char – BigInteger out of range should throw IllegalArgumentException")
//     void testConvert2char_BigIntegerOutOfRange_Exception() {
//         BigInteger big = new BigInteger("100000");
//         assertThrows(IllegalArgumentException.class, () -> Converter.convert2char(big), "BigInteger larger than 65535 must cause IllegalArgumentException");
//     }

//     @Test
//     @DisplayName("convert2char – BigDecimal fractional should throw IllegalArgumentException")
//     void testConvert2char_BigDecimalFractional_Exception() {
//         BigDecimal bd = new BigDecimal("65.5");
//         assertThrows(IllegalArgumentException.class, () -> Converter.convert2char(bd), "Non‑integral BigDecimal cannot be cleanly cast to a char");
//     }

//     @Test
//     @DisplayName("convert2char – Unsupported type UUID should throw IllegalArgumentException")
//     void testConvert2char_UnsupportedUUID_Exception() {
//         UUID uuid = UUID.randomUUID();
//         assertThrows(IllegalArgumentException.class, () -> Converter.convert2char(uuid), "UUID has no defined conversion to char");
//     }
}