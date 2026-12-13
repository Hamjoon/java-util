package com.cedarsoftware.util.convert;

import java.math.BigDecimal;
import com.cedarsoftware.util.Convention;

class NumberConversions_toCharacter_Test {

    /**
     * Shared Converter instance used by all test cases.
     */
    private static Converter converter;

//     @AfterAll
    static void teardownAfterAll() {
        // Help GC – not strictly required but keeps the pattern consistent.
        converter = null;
    }

//     private static Stream<Arguments> validCharacterProvider() {
//         return // Integer within range
//         Stream.// Integer within range
//         of(// Zero value
//         Arguments.of(65, 'A'), // String representing the max char value
//         Arguments.of(0, '\u0000'), // Typical in‑range numeric value
//         Arguments.of("65535", '\uffff'), // Double whole‑number
//         Arguments.of(12345, (char) 12345), // Double with fractional part (truncates toward zero)
//         Arguments.of(65.0d, 'A'), // String representing a floating‑point number
//         Arguments.of(66.9d, 'B'), // Float primitive
//         Arguments.of("67.0", 'C'), // BigDecimal
//         Arguments.of(68.0f, 'D'), // BigInteger
//         Arguments.of(new BigDecimal("69"), 'E'), // AtomicInteger
//         Arguments.of(new BigInteger("70"), 'F'), // AtomicLong
//         Arguments.of(new AtomicInteger(71), 'G'), // Boundary – max char code as int
//         Arguments.of(new AtomicLong(72L), 'H'), // String "0"
//         Arguments.of(65535, '\uffff'), // Explicit integer zero (duplicate check)
//         Arguments.of("0", '\u0000'), // Mid‑range value
//         Arguments.of(Integer.valueOf(0), '\u0000'), // Primitive wrappers
//         Arguments.of(32767, (char) 32767), Arguments.of(Byte.valueOf((byte) 73), 'I'), Arguments.of(Short.valueOf((short) 74), 'J'), Arguments.of(Integer.valueOf(75), 'K'), Arguments.of(Long.valueOf(76L), 'L'));
//     }

//     private static Stream<Arguments> outOfRangeProvider() {
//         return // BigDecimal out of range
//         Stream.// BigDecimal out of range
//         of(// BigDecimal out of range
//         Arguments.of(-1), // BigDecimal out of range
//         Arguments.of(70000), // BigInteger out of range
//         Arguments.of(new BigDecimal("70000")), Arguments.of(new BigInteger("80000")));
//     }

//     private static Stream<Arguments> invalidInputProvider() {
//         return // Non‑numeric string
//         Stream.// Non‑numeric string
//         of(// Null input
//         Arguments.of("abc", "non‑numeric string"), // Empty string
//         Arguments.of(null, "null input"), // Whitespace‑only string
//         Arguments.of("", "empty string"), // Boolean true
//         Arguments.of("   ", "whitespace string"), // Boolean false
//         Arguments.of(Boolean.TRUE, "boolean true"), // Array (int[])
//         Arguments.of(Boolean.FALSE, "boolean false"), // Collection (Map with a list)
//         Arguments.of(new int[] { 1, 2, 3 }, "int array"), // Special floating‑point values
//         Arguments.of(Collections.singletonMap("list", Arrays.asList(4, 5)), "map containing a list"), // Character object (should not be considered numeric for toLong)
//         Arguments.of(Double.NaN, "Double.NaN"), // Character object (should not be considered numeric for toLong)
//         Arguments.of(Double.POSITIVE_INFINITY, "Double.POSITIVE_INFINITY"), // Character object (should not be considered numeric for toLong)
//         Arguments.of(Float.NEGATIVE_INFINITY, "Float.NEGATIVE_INFINITY"), Arguments.of(Character.valueOf('Z'), "Character instance"));
//     }

    /**
     * Convert an {@code Object} to a {@code long}.  This helper is used by the
     * {@code toCharacter} implementation but is also public for potential reuse.
     *
     * @param from      the source object
     * @param converter a {@link Converter} instance (currently unused)
     * @return the long value represented by {@code from}
     * @throws IllegalArgumentException if the conversion cannot be performed
     */
    public static long toLong(Object from, Converter converter) {
        // null check – provide a clear message
        Convention.throwIfNull(from, "from");
        // Numbers (including AtomicInteger/Long, BigInteger, BigDecimal, etc.)
        if (from instanceof Number) {
            // Reject NaN / infinite for floating‑point types
            if (from instanceof Double) {
                double d = ((Double) from).doubleValue();
                if (Double.isNaN(d) || Double.isInfinite(d)) {
                    throw new IllegalArgumentException("Double value is not a finite number: " + d);
                }
            } else if (from instanceof Float) {
                float f = ((Float) from).floatValue();
                if (Float.isNaN(f) || Float.isInfinite(f)) {
                    throw new IllegalArgumentException("Float value is not a finite number: " + f);
                }
            }
            // truncates toward zero for floating types
            return ((Number) from).longValue();
        }
        // Strings – parse using BigDecimal to handle large values and decimal points
        if (from instanceof String) {
            String s = ((String) from).trim();
            Convention.throwIfNullOrEmpty(s, "String value is null or empty");
            try {
                BigDecimal bd = new BigDecimal(s);
                // truncates any fractional part
                return bd.longValue();
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("Cannot parse String to a number: \"" + s + "\"", e);
            }
        }
        // Anything else is unsupported
        throw new IllegalArgumentException("Unsupported type for conversion to long: " + from.getClass().getName());
    }

    /**
     * Convert an {@code Object} to a {@code char}.  The method accepts numbers,
     * numeric strings, and {@link Character} instances.  All other inputs result
     * in an {@link IllegalArgumentException}.
     *
     * @param from      the source object
     * @param converter a {@link Converter} instance (currently unused)
     * @return a {@code char} representing the numeric value of {@code from}
     * @throws IllegalArgumentException if {@code from} cannot be converted or
     *                                  if the numeric value is outside the range
     *                                  {@code 0 .. Character.MAX_VALUE}
     */
    public static char toCharacter(Object from, Converter converter) {
        // null check – produce a clear IllegalArgumentException (tests expect this)
        Convention.throwIfNull(from, "from");
        // Direct Character – return as‑is
        if (from instanceof Character) {
            return ((Character) from).charValue();
        }
        long value;
        // Numbers (including Atomic types, BigInteger, BigDecimal, etc.)
        if (from instanceof Number) {
            // Reject NaN / infinite for floating‑point numbers
            if (from instanceof Double) {
                double d = ((Double) from).doubleValue();
                if (Double.isNaN(d) || Double.isInfinite(d)) {
                    throw new IllegalArgumentException("Double value is not a finite number: " + d);
                }
            } else if (from instanceof Float) {
                float f = ((Float) from).floatValue();
                if (Float.isNaN(f) || Float.isInfinite(f)) {
                    throw new IllegalArgumentException("Float value is not a finite number: " + f);
                }
            }
            // truncates toward zero
            value = ((Number) from).longValue();
        } else // Strings – parse using BigDecimal
        if (from instanceof String) {
            String s = ((String) from).trim();
            Convention.throwIfNullOrEmpty(s, "String value is null or empty");
            try {
                BigDecimal bd = new BigDecimal(s);
                // truncates any fractional part
                value = bd.longValue();
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("Cannot parse String to a number: \"" + s + "\"", e);
            }
        } else {
            // Unsupported type
            throw new IllegalArgumentException("Unsupported type for conversion to char: " + from.getClass().getName());
        }
        // Range check – must be within the char range
        if (value < 0 || value > Character.MAX_VALUE) {
            throw new IllegalArgumentException("Value out of range for char: " + value);
        }
        return (char) value;
    }

//     @Test
//     void toCharacter_fromIntegerWithinRange_returnsCorrectChar() {
//         // given
//         // ASCII 'A'
//         Integer source = 65;
//         // when
//         char result = NumberConversions.toCharacter(source, converter);
//         // then
//         assertEquals('A', result);
//     }

//     @Test
//     void toCharacter_fromStringWithinRange_returnsCorrectChar() {
//         // given
//         // ASCII 'B'
//         String source = "66";
//         // when
//         char result = NumberConversions.toCharacter(source, converter);
//         // then
//         assertEquals('B', result);
//     }

//     @Test
//     void toCharacter_fromCharacterReturnsSameChar() {
//         // given
//         Character source = 'C';
//         // when
//         char result = NumberConversions.toCharacter(source, converter);
//         // then
//         assertEquals('C', result);
//     }

//     @Test
//     void toCharacter_fromLongWithinRange_returnsCorrectChar() {
//         // given
//         // Greek capital letter Omega (Ω)
//         Long source = 0x03A9L;
//         // when
//         char result = NumberConversions.toCharacter(source, converter);
//         // then
//         assertEquals('\u03A9', result);
//     }

//     @Test
//     void toCharacter_valueGreaterThanMax_throwsIllegalArgumentException() {
//         // given
//         // 65536
//         int outOfRange = Character.MAX_VALUE + 1;
//         // when / then
//         IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> NumberConversions.toCharacter(outOfRange, converter));
//         assertTrue(ex.getMessage().contains("out of range"));
//     }

//     @Test
//     void toCharacter_negativeValue_throwsIllegalArgumentException() {
//         // given
//         int negative = -5;
//         // when / then
//         IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> NumberConversions.toCharacter(negative, converter));
//         assertTrue(ex.getMessage().contains("out of range"));
//     }

//     @ParameterizedTest(name = "[{index}] from={0} => expected=''{1}''")
//     @MethodSource("validCharacterProvider")
//     void toCharacter_validValues(Object from, char expected) {
//         // when
//         char result = NumberConversions.toCharacter(from, converter);
//         // then
//         assertEquals(expected, result);
//     }

//     @ParameterizedTest(name = "[{index}] from={0} should throw IllegalArgumentException")
//     @MethodSource("outOfRangeProvider")
//     void toCharacter_outOfRangeValues(Object from) {
//         IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> NumberConversions.toCharacter(from, converter));
//         // The message must contain the offending value.
//         assertTrue(ex.getMessage().contains("out of range"), () -> "Exception message does not contain expected text: " + ex.getMessage());
//     }

//     @ParameterizedTest(name = "[{index}] from={0} (type={1}) should throw IllegalArgumentException")
//     @MethodSource("invalidInputProvider")
//     void toCharacter_invalidInputs(Object from, String description) {
//         IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> NumberConversions.toCharacter(from, converter));
//         // For most cases we only need to ensure an exception is thrown.
//         // For the special “out of range” cases we already covered them above.
//         assertNotNull(ex.getMessage(), "Exception message should not be null");
//     }

//     @Test
//     void toCharacter_negativeValue_messageContainsValue() {
//         int negative = -5;
//         IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> NumberConversions.toCharacter(negative, converter));
//         assertTrue(ex.getMessage().contains(String.valueOf(negative)), "Exception message should contain the offending value");
//     }

//     @Test
//     void toCharacter_valueGreaterThanMax_messageContainsValue() {
//         // 65536
//         int tooBig = Character.MAX_VALUE + 1;
//         IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> NumberConversions.toCharacter(tooBig, converter));
//         assertTrue(ex.getMessage().contains(String.valueOf(tooBig)), "Exception message should contain the offending value");
//     }
}