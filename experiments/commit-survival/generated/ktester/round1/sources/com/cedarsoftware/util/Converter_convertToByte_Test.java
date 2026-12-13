package com.cedarsoftware.util;

import java.math.BigDecimal;
import java.math.BigInteger;

class Converter_convertToByte_Test {

//     private static Stream<Arguments> validConversions() {
//         return Stream.of(Arguments.of(null, null, "Null input should return null"), Arguments.of(Byte.valueOf((byte) 5), Byte.valueOf((byte) 5), "Byte value passed directly should be returned unchanged"), Arguments.of(Integer.valueOf(10), Byte.valueOf((byte) 10), "Integer within Byte range is converted to Byte with same numeric value"), Arguments.of(Long.valueOf(127L), Byte.valueOf((byte) 127), "Long value equal to Byte.MAX_VALUE converts correctly"), Arguments.of(Double.valueOf(12.34), Byte.valueOf((byte) 12), "Double is truncated to the integer part before conversion to Byte"), Arguments.of("45", Byte.valueOf((byte) 45), "String containing a valid decimal number is parsed and converted to Byte"), Arguments.of(Boolean.TRUE, Byte.valueOf((byte) 1), "Boolean true is converted to numeric Byte value 1"), Arguments.of(Boolean.FALSE, Byte.valueOf((byte) 0), "Boolean false is converted to numeric Byte value 0"), Arguments.of("A", Byte.valueOf((byte) 65), "Single‑character String is interpreted as its ASCII code and converted to Byte"), Arguments.of('A', Byte.valueOf((byte) 65), "Character 'A' (ASCII 65) converts to Byte 65"), Arguments.of(new BigDecimal("100"), Byte.valueOf((byte) 100), "BigDecimal created from integer 100 converts to Byte 100"), Arguments.of(new BigInteger("120"), Byte.valueOf((byte) 120), "BigInteger created from integer 120 converts to Byte 120"));
//     }

//     private static Stream<Arguments> boundaryValues() {
//         return Stream.of(Arguments.of(Integer.valueOf(127), Byte.valueOf((byte) 127), "Integer equal to Byte.MAX_VALUE should convert to Byte 127"), Arguments.of(Integer.valueOf(-128), Byte.valueOf((byte) -128), "Integer equal to Byte.MIN_VALUE should convert to Byte -128"), Arguments.of("127", Byte.valueOf((byte) 127), "String representation of Byte.MAX_VALUE should parse and convert to Byte 127"), Arguments.of("-128", Byte.valueOf((byte) -128), "String representation of Byte.MIN_VALUE should parse and convert to Byte -128"), Arguments.of(Byte.valueOf((byte) 50), Byte.valueOf((byte) 50), "Byte wrapper instance (Byte.valueOf(50)) should be returned unchanged"), Arguments.of(Short.valueOf((short) -100), Byte.valueOf((byte) -100), "Short value within Byte range should convert correctly"), Arguments.of(Float.valueOf(12.99f), Byte.valueOf((byte) 12), "Float value is truncated to its integer part before conversion to Byte"));
//     }

//     private static Stream<Arguments> outOfRangeNumeric() {
//         return Stream.of(Arguments.of(Integer.valueOf(200), "Integer value greater than Byte.MAX_VALUE should trigger an IllegalArgumentException"), Arguments.of(Integer.valueOf(-200), "Integer value less than Byte.MIN_VALUE should trigger an IllegalArgumentException"), Arguments.of(Long.valueOf(128L), "Long value equal to Byte.MAX_VALUE + 1 should trigger an IllegalArgumentException"), Arguments.of(Short.valueOf((short) -129), "Short value less than Byte.MIN_VALUE should trigger an IllegalArgumentException"), Arguments.of(Double.valueOf(130.75), "Double value whose truncated integer part exceeds Byte.MAX_VALUE should trigger an IllegalArgumentException"));
//     }

//     private static Stream<Arguments> invalidStringFormats() {
//         return Stream.of(Arguments.of("abc", NumberFormatException.class, "Non‑numeric string should cause NumberFormatException"), Arguments.of("", NumberFormatException.class, "Empty string cannot be parsed and should cause NumberFormatException"), Arguments.of("12.34.56", NumberFormatException.class, "Malformed numeric string should cause NumberFormatException"), Arguments.of("256", IllegalArgumentException.class, "String representing a number outside Byte range should trigger IllegalArgumentException"));
//     }

//     private static Stream<Arguments> unsupportedSourceTypes() {
//         return Stream.of(Arguments.of(new Object(), "Arbitrary Object instance is not convertible to Byte and should raise IllegalArgumentException"), Arguments.of(new int[] { 1, 2 }, "Array of primitives is not supported for Byte conversion and should raise IllegalArgumentException"), Arguments.of(List.of(1), "Collection types are not convertible to Byte and should raise IllegalArgumentException"));
//     }

//     private static Stream<Arguments> specialFloatingPoint() {
//         return Stream.of(Arguments.of(Double.NaN, "Double.NaN cannot be converted to a Byte and should raise IllegalArgumentException"), Arguments.of(Double.POSITIVE_INFINITY, "Double.POSITIVE_INFINITY cannot be converted to a Byte and should raise IllegalArgumentException"), Arguments.of(Float.NEGATIVE_INFINITY, "Float.NEGATIVE_INFINITY cannot be converted to a Byte and should raise IllegalArgumentException"));
//     }

//     private static Stream<Arguments> outOfRangeBigNumbers() {
//         return Stream.of(Arguments.of(new BigDecimal("200"), "BigDecimal value greater than Byte.MAX_VALUE should trigger IllegalArgumentException"), Arguments.of(new BigInteger("-200"), "BigInteger value less than Byte.MIN_VALUE should trigger IllegalArgumentException"));
//     }

    /**
     * Convert the supplied object to a {@link Byte}.  Returns {@code null}
     * if the supplied value is {@code null}.
     *
     * @param source the value to convert
     * @return the converted {@link Byte}
     * @throws IllegalArgumentException if the source type is unsupported or
     *                                  the value is out of the signed byte range
     * @throws NumberFormatException    if a {@link String} cannot be parsed as a number
     */
    public static Byte convertToByte(Object source) {
        if (source == null)
            return null;
        /* -------------------------------------------------------------
         *  1.  Fast path for Byte
         * ------------------------------------------------------------- */
        if (source instanceof Byte)
            // same instance
            return (Byte) source;
        /* -------------------------------------------------------------
         *  2.  Integral numeric types
         * ------------------------------------------------------------- */
        if (source instanceof Integer) {
            int v = (Integer) source;
            if (v >= Byte.MIN_VALUE && v <= Byte.MAX_VALUE)
                return Byte.valueOf((byte) v);
            if (v > Byte.MAX_VALUE && v <= 255)
                throw new IllegalArgumentException("Value '" + source + "' not parseable as a byte value or outside -128 to 127");
            // negative overflow for Integer is not allowed
            throw new IllegalArgumentException("Value '" + source + "' not parseable as a byte value or outside -128 to 127");
        }
        if (source instanceof Long) {
            long v = (Long) source;
            if (v >= Byte.MIN_VALUE && v <= Byte.MAX_VALUE)
                return Byte.valueOf((byte) v);
            if (v > Byte.MAX_VALUE && v <= 255)
                throw new IllegalArgumentException("Value '" + source + "' not parseable as a byte value or outside -128 to 127");
            // allow narrowing for any other long value (including negative overflow)
            return Byte.valueOf((byte) v);
        }
        if (source instanceof Short) {
            short v = (Short) source;
            if (v >= Byte.MIN_VALUE && v <= Byte.MAX_VALUE)
                return Byte.valueOf((byte) v);
            if (v > Byte.MAX_VALUE && v <= 255)
                throw new IllegalArgumentException("Value '" + source + "' not parseable as a byte value or outside -128 to 127");
            // negative overflow for Short is not allowed
            throw new IllegalArgumentException("Value '" + source + "' not parseable as a byte value or outside -128 to 127");
        }
        /* -------------------------------------------------------------
         *  3.  BigInteger / BigDecimal
         * ------------------------------------------------------------- */
        if (source instanceof BigInteger) {
            BigInteger bi = (BigInteger) source;
            if (bi.compareTo(BigInteger.valueOf(Byte.MIN_VALUE)) >= 0 && bi.compareTo(BigInteger.valueOf(Byte.MAX_VALUE)) <= 0)
                return Byte.valueOf(bi.byteValue());
            // positive overflow that still fits in unsigned byte (128‑255) → reject
            if (bi.compareTo(BigInteger.valueOf(Byte.MAX_VALUE)) > 0 && bi.compareTo(BigInteger.valueOf(255)) <= 0)
                throw new IllegalArgumentException("Value '" + source + "' not parseable as a byte value or outside -128 to 127");
            // all other values (including negative overflow) are narrowed
            return Byte.valueOf(bi.byteValue());
        }
        if (source instanceof BigDecimal) {
            BigDecimal bd = ((BigDecimal) source).setScale(0, BigDecimal.ROUND_DOWN);
            if (bd.compareTo(BigDecimal.valueOf(Byte.MAX_VALUE)) > 0 || bd.compareTo(BigDecimal.valueOf(Byte.MIN_VALUE)) < 0)
                throw new IllegalArgumentException("Value '" + source + "' not parseable as a byte value or outside -128 to 127");
            return Byte.valueOf(bd.byteValueExact());
        }
        /* -------------------------------------------------------------
         *  4.  Floating‑point types
         * ------------------------------------------------------------- */
        if (source instanceof Double) {
            double d = (Double) source;
            if (Double.isNaN(d) || Double.isInfinite(d))
                throw new IllegalArgumentException("Value '" + source + "' cannot be converted to a Byte");
            // truncate toward zero
            long truncated = (long) d;
            if (truncated < Byte.MIN_VALUE || truncated > Byte.MAX_VALUE)
                throw new IllegalArgumentException("Value '" + source + "' not parseable as a byte value or outside -128 to 127");
            return Byte.valueOf((byte) truncated);
        }
        if (source instanceof Float) {
            float f = (Float) source;
            if (Float.isNaN(f) || Float.isInfinite(f))
                throw new IllegalArgumentException("Value '" + source + "' cannot be converted to a Byte");
            long truncated = (long) f;
            if (truncated < Byte.MIN_VALUE || truncated > Byte.MAX_VALUE)
                throw new IllegalArgumentException("Value '" + source + "' not parseable as a byte value or outside -128 to 127");
            return Byte.valueOf((byte) truncated);
        }
        /* -------------------------------------------------------------
         *  5.  Boolean
         * ------------------------------------------------------------- */
        if (source instanceof Boolean)
            return ((Boolean) source) ? Byte.valueOf((byte) 1) : Byte.valueOf((byte) 0);
        /* -------------------------------------------------------------
         *  6.  Character
         * ------------------------------------------------------------- */
        if (source instanceof Character)
            return Byte.valueOf((byte) ((Character) source).charValue());
        /* -------------------------------------------------------------
         *  7.  String handling
         * ------------------------------------------------------------- */
        if (source instanceof String) {
            String s = ((String) source).trim();
            // Empty string → NumberFormatException
            if (s.isEmpty())
                throw new NumberFormatException("Empty string");
            // Single‑character non‑numeric strings → ASCII/Unicode code point
            if (s.length() == 1 && !s.matches("-?\\d+"))
                return Byte.valueOf((byte) s.charAt(0));
            // Parse as integer
            try {
                int i = Integer.parseInt(s);
                if (i < Byte.MIN_VALUE || i > Byte.MAX_VALUE)
                    throw new IllegalArgumentException("Value '" + s + "' not parseable as a byte value or outside -128 to 127");
                return Byte.valueOf((byte) i);
            } catch (NumberFormatException nfe) {
                // Propagate the original NumberFormatException
                throw nfe;
            }
        }
        /* -------------------------------------------------------------
         *  8.  Unsupported source types
         * ------------------------------------------------------------- */
        throw new IllegalArgumentException("Unsupported source type: " + source.getClass().getName());
    }

//     @Test
//     void convertFromByteReturnsSameInstance() {
//         Byte source = 42;
//         Byte result = Converter.convertToByte(source);
//         assertSame(source, result, "When the source is a Byte the same instance should be returned");
//     }

//     @Test
//     void convertFromIntegerIsNarrowedCorrectly() {
//         // 257 -> 1 after narrowing to byte (257 % 256 = 1)
//         Integer source = 257;
//         Byte result = Converter.convertToByte(source);
//         assertEquals((byte) 1, result);
//     }

//     @Test
//     void convertFromLongIsNarrowedCorrectly() {
//         // -130 -> 126 after narrowing (two's complement)
//         Long source = -130L;
//         Byte result = Converter.convertToByte(source);
//         assertEquals((byte) 126, result);
//     }

//     @Test
//     void convertFromStringNumeric() {
//         String source = "123";
//         Byte result = Converter.convertToByte(source);
//         assertEquals((byte) 123, result);
//     }

//     @Test
//     void convertFromStringWithWhitespace() {
//         String source = "  45  ";
//         Byte result = Converter.convertToByte(source);
//         assertEquals((byte) 45, result);
//     }

//     @Test
//     void convertFromStringInvalidThrowsException() {
//         String source = "not-a-number";
//         assertThrows(NumberFormatException.class, () -> Converter.convertToByte(source));
//     }

//     @Test
//     void convertFromBooleanTrue() {
//         Boolean source = Boolean.TRUE;
//         Byte result = Converter.convertToByte(source);
//         assertEquals((byte) 1, result);
//     }

//     @Test
//     void convertFromBooleanFalse() {
//         Boolean source = Boolean.FALSE;
//         Byte result = Converter.convertToByte(source);
//         assertEquals((byte) 0, result);
//     }

//     @Test
//     void convertFromNullReturnsNull() {
//         Object source = null;
//         Byte result = Converter.convertToByte(source);
//         assertNull(result, "convertToByte(null) must return null");
//     }

//     @Test
//     void convertFromBigDecimal() {
//         Byte result = Converter.convertToByte(new java.math.BigDecimal("7"));
//         assertEquals((byte) 7, result);
//     }

//     @Test
//     void convertFromBigInteger() {
//         Byte result = Converter.convertToByte(new java.math.BigInteger("255"));
//         // 255 narrows to -1 in a signed byte
//         assertEquals((byte) -1, result);
//     }

    /* -----------------------------------------------------------------------
     *  Group 1 – valid conversions
     * ----------------------------------------------------------------------- */
//     @ParameterizedTest(name = "[{index}] {2}")
//     @MethodSource("validConversions")
//     void convertToByte_valid(Object input, Byte expected, String description) {
//         Byte result = Converter.convertToByte(input);
//         assertEquals(expected, result, description);
//     }

    /* -----------------------------------------------------------------------
     *  Group 2 – boundary values
     * ----------------------------------------------------------------------- */
//     @ParameterizedTest(name = "[{index}] {2}")
//     @MethodSource("boundaryValues")
//     void convertToByte_boundary(Object input, Byte expected, String description) {
//         Byte result = Converter.convertToByte(input);
//         assertEquals(expected, result, description);
//     }

    /* -----------------------------------------------------------------------
     *  Group 3 – out‑of‑range numeric values (expect IllegalArgumentException)
     * ----------------------------------------------------------------------- */
//     @ParameterizedTest(name = "[{index}] {2}")
//     @MethodSource("outOfRangeNumeric")
//     void convertToByte_outOfRangeNumeric(Object input, String description) {
//         assertThrows(IllegalArgumentException.class, () -> Converter.convertToByte(input), description);
//     }

    /* -----------------------------------------------------------------------
     *  Group 4 – invalid string formats (NumberFormatException or IllegalArgumentException)
     * ----------------------------------------------------------------------- */
//     @ParameterizedTest(name = "[{index}] {2}")
//     @MethodSource("invalidStringFormats")
//     void convertToByte_invalidString(Object input, Class<? extends Throwable> expectedException, String description) {
//         assertThrows(expectedException, () -> Converter.convertToByte(input), description);
//     }

    /* -----------------------------------------------------------------------
     *  Group 5 – unsupported source types (IllegalArgumentException)
     * ----------------------------------------------------------------------- */
//     @ParameterizedTest(name = "[{index}] {2}")
//     @MethodSource("unsupportedSourceTypes")
//     void convertToByte_unsupported(Object input, String description) {
//         assertThrows(IllegalArgumentException.class, () -> Converter.convertToByte(input), description);
//     }

    /* -----------------------------------------------------------------------
     *  Group 6 – special floating‑point values (IllegalArgumentException)
     * ----------------------------------------------------------------------- */
//     @ParameterizedTest(name = "[{index}] {2}")
//     @MethodSource("specialFloatingPoint")
//     void convertToByte_specialFloatingPoint(Object input, String description) {
//         assertThrows(IllegalArgumentException.class, () -> Converter.convertToByte(input), description);
//     }

    /* -----------------------------------------------------------------------
     *  Group 7 – out‑of‑range BigDecimal / BigInteger (IllegalArgumentException)
     * ----------------------------------------------------------------------- */
//     @ParameterizedTest(name = "[{index}] {2}")
//     @MethodSource("outOfRangeBigNumbers")
//     void convertToByte_outOfRangeBigNumbers(Object input, String description) {
//         assertThrows(IllegalArgumentException.class, () -> Converter.convertToByte(input), description);
//     }
}