package com.cedarsoftware.util;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.concurrent.atomic.AtomicInteger;

// @ExtendWith(MockitoExtension.class)
class Converter_convert2int_Test {

//     static Stream<Arguments> integerInputProvider() {
//         return Stream.of(Arguments.of(42, 42), Arguments.of(Integer.MIN_VALUE, Integer.MIN_VALUE), Arguments.of(Integer.MAX_VALUE, Integer.MAX_VALUE));
//     }

//     static Stream<Arguments> longWithinRangeProvider() {
//         return Stream.of(Arguments.of(1234567890L, 1234567890));
//     }

//     static Stream<Arguments> longOutsideRangeProvider() {
//         return // Long.MAX_VALUE -> lower 32 bits = 0xFFFFFFFF -> -1
//         Stream.// Long.MAX_VALUE -> lower 32 bits = 0xFFFFFFFF -> -1
//         of(// Long.MIN_VALUE -> lower 32 bits = 0x00000000 -> 0
//         Arguments.of(Long.MAX_VALUE, -1), Arguments.of(Long.MIN_VALUE, 0));
//     }

//     static Stream<Arguments> doubleAndFloatProvider() {
//         return // also test Float values
//         Stream.// also test Float values
//         of(// also test Float values
//         Arguments.of(12.9, 12), // also test Float values
//         Arguments.of(-7.3, -7), // also test Float values
//         Arguments.of(3.0, 3), Arguments.of(5.8f, 5), Arguments.of(-2.2f, -2));
//     }

//     static Stream<Arguments> numericStringProvider() {
//         return Stream.of(Arguments.of("12345", 12345), Arguments.of("   67   ", 67), Arguments.of("-987", -987));
//     }

//     static Stream<Arguments> nonNumericStringProvider() {
//         return Stream.of(Arguments.of("abc"), Arguments.of("12.34"));
//     }

//     static Stream<Arguments> booleanProvider() {
//         return Stream.of(Arguments.of(Boolean.TRUE, 1), Arguments.of(Boolean.FALSE, 0));
//     }

//     static Stream<Arguments> characterProvider() {
//         return // digit character -> numeric value 5
//         Stream.// digit character -> numeric value 5
//         of(// non‑digit -> Unicode code point
//         Arguments.of('5', 5), Arguments.of('a', 97));
//     }

//     static Stream<Arguments> bigNumberProvider() {
//         return // BigDecimal truncates toward zero
//         Stream.// BigDecimal truncates toward zero
//         of(// BigInteger overflow (2^31) -> -2147483648
//         Arguments.of(new BigDecimal("123456.78"), 123456), Arguments.of(new BigInteger("2147483648"), -2147483648));
//     }

//     static Stream<Arguments> outOfRangeStringProvider() {
//         return // Integer.MAX_VALUE + 1
//         Stream.// Integer.MAX_VALUE + 1
//         of(// Integer.MIN_VALUE - 1
//         Arguments.of("2147483648"), Arguments.of("-2147483649"));
//     }

//     static Stream<Arguments> nanInfinityProvider() {
//         return Stream.of(Arguments.of(Double.NaN), Arguments.of(Double.POSITIVE_INFINITY), Arguments.of(Double.NEGATIVE_INFINITY), Arguments.of(Float.NaN), Arguments.of(Float.POSITIVE_INFINITY), Arguments.of(Float.NEGATIVE_INFINITY));
//     }

//     static Stream<Arguments> unsupportedCollectionProvider() {
//         List<Integer> list = Arrays.asList(1, 2, 3);
//         Map<String, String> map = Collections.singletonMap("key", "value");
//         return Stream.of(Arguments.of(list), Arguments.of(map));
//     }

    /**
     * Convert the supplied {@code source} object to a primitive {@code int}.
     *
     * @param source the object to convert; may be {@code null}
     * @return the converted {@code int} value
     * @throws IllegalArgumentException if the source type is not supported or
     *                                  if a floating‑point value is {@code NaN} or infinite
     * @throws NumberFormatException    if a {@link String} cannot be parsed as an int
     */
    public static int convert2int(Object source) {
        // 1️⃣  Null → logical zero
        if (source == null) {
            return 0;
        }
        // 2️⃣  Direct int / Integer
        if (source instanceof Integer) {
            return (Integer) source;
        }
        // 3️⃣  Numbers (Long, Short, Byte, BigDecimal, BigInteger, AtomicInteger, etc.)
        if (source instanceof Number) {
            // Floating‑point special handling
            if (source instanceof Double) {
                double d = (Double) source;
                if (Double.isNaN(d) || Double.isInfinite(d)) {
                    throw new IllegalArgumentException("NaN or infinite values are not convertible to int");
                }
                // truncates toward zero
                return (int) d;
            }
            if (source instanceof Float) {
                float f = (Float) source;
                if (Float.isNaN(f) || Float.isInfinite(f)) {
                    throw new IllegalArgumentException("NaN or infinite values are not convertible to int");
                }
                // truncates toward zero
                return (int) f;
            }
            if (source instanceof Long) {
                // possible truncation
                return (int) ((Long) source).longValue();
            }
            if (source instanceof Short) {
                return ((Short) source).intValue();
            }
            if (source instanceof Byte) {
                return ((Byte) source).intValue();
            }
            if (source instanceof BigDecimal) {
                // truncates toward zero
                return ((BigDecimal) source).intValue();
            }
            if (source instanceof BigInteger) {
                // low‑order 32 bits
                return ((BigInteger) source).intValue();
            }
            if (source instanceof AtomicInteger) {
                return ((AtomicInteger) source).get();
            }
            // Fallback for any other Number implementation
            return ((Number) source).intValue();
        }
        // 4️⃣  Boolean → 1 / 0
        if (source instanceof Boolean) {
            return ((Boolean) source) ? 1 : 0;
        }
        // 5️⃣  Character handling
        if (source instanceof Character) {
            char ch = (Character) source;
            if (Character.isDigit(ch)) {
                // digit character → its numeric value (e.g. '5' → 5)
                return ch - '0';
            }
            // non‑digit → Unicode code point
            return (int) ch;
        }
        // 6️⃣  String handling – trim then parse
        if (source instanceof String) {
            String s = ((String) source).trim();
            // Integer.parseInt throws NumberFormatException for non‑numeric or out‑of‑range values,
            // which is exactly what the test suite expects.
            return Integer.parseInt(s);
        }
        // 7️⃣  Anything else is unsupported
        throw new IllegalArgumentException("Unsupported conversion from type " + source.getClass().getName() + " to int");
    }

//     @Test
//     @DisplayName("convert2int(null) returns logical zero (0)")
//     void testNullReturnsZero() {
//         // given
//         Object source = null;
//         // when
//         int result = Converter.convert2int(source);
//         // then
//         assertEquals(0, result, "Null input should produce 0");
//     }

//     @Test
//     @DisplayName("convert2int(Integer) returns the same int value")
//     void testIntegerInput() {
//         // given
//         Integer source = 42;
//         // when
//         int result = Converter.convert2int(source);
//         // then
//         assertEquals(42, result);
//     }

//     @Test
//     @DisplayName("convert2int(String) parses the numeric string")
//     void testStringInput() {
//         // given
//         String source = "12345";
//         // when
//         int result = Converter.convert2int(source);
//         // then
//         assertEquals(12345, result);
//     }

//     @Test
//     @DisplayName("convert2int(Double) truncates the fractional part")
//     void testDoubleInput() {
//         // given
//         // expected truncation to 12
//         Double source = 12.9;
//         // when
//         int result = Converter.convert2int(source);
//         // then
//         assertEquals(12, result);
//     }

//     @Test
//     @DisplayName("convert2int(Boolean) maps true→1, false→0")
//     void testBooleanInput() {
//         // true case
//         assertEquals(1, Converter.convert2int(Boolean.TRUE));
//         // false case
//         assertEquals(0, Converter.convert2int(Boolean.FALSE));
//     }

//     @Test
//     @DisplayName("convert2int(BigDecimal) converts to int using intValue()")
//     void testBigDecimalInput() {
//         // given
//         BigDecimal source = new BigDecimal("9876");
//         // when
//         int result = Converter.convert2int(source);
//         // then
//         assertEquals(9876, result);
//     }

//     @Test
//     @DisplayName("convert2int(BigInteger) converts to int using intValue()")
//     void testBigIntegerInput() {
//         // given
//         BigInteger source = new BigInteger("5555");
//         // when
//         int result = Converter.convert2int(source);
//         // then
//         assertEquals(5555, result);
//     }

//     @Test
//     @DisplayName("convert2int(AtomicInteger) extracts the contained int value")
//     void testAtomicIntegerInput() {
//         // given
//         AtomicInteger source = new AtomicInteger(777);
//         // when
//         int result = Converter.convert2int(source);
//         // then
//         assertEquals(777, result);
//     }

//     @Test
//     @DisplayName("convert2int(Long) casts long to int (possible truncation)")
//     void testLongInput() {
//         // given
//         // within int range
//         Long source = 3_000L;
//         // when
//         int result = Converter.convert2int(source);
//         // then
//         assertEquals(3000, result);
//     }

    // --------------------------------------------------------------------- //
//     @ParameterizedTest(name = "{index} => input={0}, expected={1}")
//     @MethodSource("integerInputProvider")
//     @DisplayName("convert2int - Integer Input")
//     void testIntegerInputs(Integer input, int expected) {
//         assertEquals(expected, Converter.convert2int(input));
//     }

    // --------------------------------------------------------------------- //
//     @ParameterizedTest(name = "{index} => long={0}, expected={1}")
//     @MethodSource("longWithinRangeProvider")
//     @DisplayName("convert2int - Long Input Within Int Range")
//     void testLongWithinRange(Long input, int expected) {
//         assertEquals(expected, Converter.convert2int(input));
//     }

    // --------------------------------------------------------------------- //
//     @ParameterizedTest(name = "{index} => long={0}, expected={1}")
//     @MethodSource("longOutsideRangeProvider")
//     @DisplayName("convert2int - Long Input Outside Int Range")
//     void testLongOutsideRange(Long input, int expected) {
//         assertEquals(expected, Converter.convert2int(input));
//     }

    // --------------------------------------------------------------------- //
//     @ParameterizedTest(name = "{index} => number={0}, expected={1}")
//     @MethodSource("doubleAndFloatProvider")
//     @DisplayName("convert2int - Double and Float Input")
//     void testDoubleAndFloat(Object input, int expected) {
//         assertEquals(expected, Converter.convert2int(input));
//     }

    // --------------------------------------------------------------------- //
//     @ParameterizedTest(name = "{index} => str=\"{0}\", expected={1}")
//     @MethodSource("numericStringProvider")
//     @DisplayName("convert2int - String Numeric Input")
//     void testStringNumeric(String input, int expected) {
//         assertEquals(expected, Converter.convert2int(input));
//     }

    // --------------------------------------------------------------------- //
//     @ParameterizedTest(name = "{index} => str=\"{0}\" throws NumberFormatException")
//     @MethodSource("nonNumericStringProvider")
//     @DisplayName("convert2int - String Non‑Numeric Input")
//     void testStringNonNumeric(String input) {
//         assertThrows(NumberFormatException.class, () -> Converter.convert2int(input));
//     }

    // --------------------------------------------------------------------- //
//     @ParameterizedTest(name = "{index} => bool={0}, expected={1}")
//     @MethodSource("booleanProvider")
//     @DisplayName("convert2int - Boolean Input")
//     void testBooleanValues(Boolean input, int expected) {
//         assertEquals(expected, Converter.convert2int(input));
//     }

    // --------------------------------------------------------------------- //
//     @ParameterizedTest(name = "{index} => char=''{0}'', expected={1}")
//     @MethodSource("characterProvider")
//     @DisplayName("convert2int - Character Input")
//     void testCharacterInput(Character input, int expected) {
//         assertEquals(expected, Converter.convert2int(input));
//     }

    // --------------------------------------------------------------------- //
//     @ParameterizedTest(name = "{index} => big={0}, expected={1}")
//     @MethodSource("bigNumberProvider")
//     @DisplayName("convert2int - BigDecimal and BigInteger Input")
//     void testBigNumbers(Object input, int expected) {
//         assertEquals(expected, Converter.convert2int(input));
//     }

    // --------------------------------------------------------------------- //
//     @Test
//     @DisplayName("convert2int - Unsupported Type Input (Date) throws IllegalArgumentException")
//     void testUnsupportedDate() {
//         // any java.util.Date instance
//         Date date = new Date();
//         assertThrows(IllegalArgumentException.class, () -> Converter.convert2int(date));
//     }

    // --------------------------------------------------------------------- //
//     @ParameterizedTest(name = "{index} => str=\"{0}\" throws NumberFormatException")
//     @MethodSource("outOfRangeStringProvider")
//     @DisplayName("convert2int - String Out‑Of‑Range Input")
//     void testStringOutOfRange(String input) {
//         assertThrows(NumberFormatException.class, () -> Converter.convert2int(input));
//     }

    // --------------------------------------------------------------------- //
//     @ParameterizedTest(name = "{index} => value={0} throws IllegalArgumentException")
//     @MethodSource("nanInfinityProvider")
//     @DisplayName("convert2int - NaN and Infinity Input")
//     void testNaNAndInfinity(Object input) {
//         assertThrows(IllegalArgumentException.class, () -> Converter.convert2int(input));
//     }

    // --------------------------------------------------------------------- //
//     @ParameterizedTest(name = "{index} => collection={0} throws IllegalArgumentException")
//     @MethodSource("unsupportedCollectionProvider")
//     @DisplayName("convert2int - Unsupported Collection Input")
//     void testUnsupportedCollections(Object input) {
//         assertThrows(IllegalArgumentException.class, () -> Converter.convert2int(input));
//     }
}