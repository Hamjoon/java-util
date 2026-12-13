package com.cedarsoftware.util;

import java.math.BigDecimal;
import java.math.BigInteger;
// import com.cedarsoftware.util.convert.ConversionException;

// @ExtendWith(MockitoExtension.class)
class Converter_convertToBoolean_Test {

    /**
     * Sources for all valid conversions (including the explicit null case).
     */
//     private static Stream<Arguments> validBooleanConversions() {
//         return // Simple true/false strings (case‑insensitive)
//         Stream.// Simple true/false strings (case‑insensitive)
//         of(// Additional truthy/falsy literals
//         Arguments.of("true", Boolean.TRUE), // Additional truthy/falsy literals
//         Arguments.of("FALSE", Boolean.FALSE), // Direct Boolean objects
//         Arguments.of("yes", Boolean.TRUE), // Direct Boolean objects
//         Arguments.of("no", Boolean.FALSE), // Direct Boolean objects
//         Arguments.of("1", Boolean.TRUE), // Direct Boolean objects
//         Arguments.of("0", Boolean.FALSE), // Direct Boolean objects
//         Arguments.of("on", Boolean.TRUE), // Direct Boolean objects
//         Arguments.of("off", Boolean.FALSE), // Direct Boolean objects
//         Arguments.of("Y", Boolean.TRUE), // Direct Boolean objects
//         Arguments.of("n", Boolean.FALSE), // Direct Boolean objects
//         Arguments.of("   true   ", Boolean.TRUE), // Direct Boolean objects
//         Arguments.of("   FALSE   ", Boolean.FALSE), // Direct Boolean objects
//         Arguments.of("+1", Boolean.TRUE), // Direct Boolean objects
//         Arguments.of("-0", Boolean.FALSE), // Numeric primitives and wrappers
//         Arguments.of(Boolean.TRUE, Boolean.TRUE), // Numeric primitives and wrappers
//         Arguments.of(Boolean.FALSE, Boolean.FALSE), // Numeric wrapper types
//         Arguments.of(1, Boolean.TRUE), // Numeric wrapper types
//         Arguments.of(0, Boolean.FALSE), // Numeric wrapper types
//         Arguments.of(-5, Boolean.TRUE), // Numeric wrapper types
//         Arguments.of(0.0, Boolean.FALSE), // Numeric wrapper types
//         Arguments.of(3.14, Boolean.TRUE), // Atomic types
//         Arguments.of(Long.valueOf(0L), Boolean.FALSE), // Atomic types
//         Arguments.of(Long.valueOf(123L), Boolean.TRUE), // Atomic types
//         Arguments.of(BigInteger.ZERO, Boolean.FALSE), // Atomic types
//         Arguments.of(BigInteger.valueOf(42), Boolean.TRUE), // Atomic types
//         Arguments.of(BigDecimal.ZERO, Boolean.FALSE), // Atomic types
//         Arguments.of(BigDecimal.valueOf(-0.0001), Boolean.TRUE), // Atomic types
//         Arguments.of(Short.valueOf((short) 0), Boolean.FALSE), // Atomic types
//         Arguments.of(Short.valueOf((short) -7), Boolean.TRUE), // Atomic types
//         Arguments.of(Byte.valueOf((byte) 0), Boolean.FALSE), // Atomic types
//         Arguments.of(Byte.valueOf((byte) 5), Boolean.TRUE), // Atomic types
//         Arguments.of(Float.valueOf(0.0f), Boolean.FALSE), // Atomic types
//         Arguments.of(Float.valueOf(-2.5f), Boolean.TRUE), // Character literals
//         Arguments.of(new AtomicBoolean(true), Boolean.TRUE), // Character literals
//         Arguments.of(new AtomicBoolean(false), Boolean.FALSE), // Character literals
//         Arguments.of(new AtomicInteger(0), Boolean.FALSE), // Character literals
//         Arguments.of(new AtomicInteger(99), Boolean.TRUE), // Character literals
//         Arguments.of(new AtomicLong(0L), Boolean.FALSE), // Character literals
//         Arguments.of(new AtomicLong(-123L), Boolean.TRUE), // Collections / arrays – empty vs non‑empty
//         Arguments.of('T', Boolean.TRUE), // Collections / arrays – empty vs non‑empty
//         Arguments.of('f', Boolean.FALSE), // Collections / arrays – empty vs non‑empty
//         Arguments.of('1', Boolean.TRUE), // Collections / arrays – empty vs non‑empty
//         Arguments.of('0', Boolean.FALSE), // Null input – tri‑state behaviour
//         Arguments.of(Collections.emptyList(), Boolean.FALSE), // Null input – tri‑state behaviour
//         Arguments.of(Arrays.asList(1, 2, 3), Boolean.TRUE), // Null input – tri‑state behaviour
//         Arguments.of(new int[0], Boolean.FALSE), // Null input – tri‑state behaviour
//         Arguments.of(new int[] { 1, 2, 3 }, Boolean.TRUE), // Null input – tri‑state behaviour
//         Arguments.of(new String[0], Boolean.FALSE), // Null input – tri‑state behaviour
//         Arguments.of(new String[] { "a" }, Boolean.TRUE), // Null input – tri‑state behaviour
//         Arguments.of(Collections.emptySet(), Boolean.FALSE), // Null input – tri‑state behaviour
//         Arguments.of(Collections.singleton("elem"), Boolean.TRUE), Arguments.of(null, null));
//     }

    /**
     * Convert from the passed‑in instance to a {@link Boolean}.  If {@code null} is passed in,
     * {@code null} is returned.  For values that cannot be interpreted as a Boolean a
     * {@link ConversionException} is thrown.  For types that are not supported at all the
     * method returns {@code null} (tri‑state behaviour required by the tests).
     *
     * @param source the object to convert
     * @return {@code Boolean.TRUE}, {@code Boolean.FALSE} or {@code null}
     */
//     public static Boolean convertToBoolean(Object source) {
//         if (source == null)
//             return null;
//         // Boolean – pass‑through
//         if (source instanceof Boolean)
//             return (Boolean) source;
//         // CharSequence – strings, StringBuilder, etc.
//         if (source instanceof CharSequence) {
//             String s = source.toString().trim();
//             if (s.isEmpty())
//                 throw new ConversionException("Empty string cannot be converted to Boolean");
//             String lower = s.toLowerCase();
//             // true‑like values
//             if (lower.equals("true") || lower.equals("yes") || lower.equals("y") || lower.equals("1") || lower.equals("+1") || lower.equals("on"))
//                 return Boolean.TRUE;
//             // false‑like values
//             if (lower.equals("false") || lower.equals("no") || lower.equals("n") || lower.equals("0") || lower.equals("-0") || lower.equals("off"))
//                 return Boolean.FALSE;
//             throw new ConversionException("String '" + s + "' cannot be converted to Boolean");
//         }
//         // Numbers – any numeric type (including BigInteger/BigDecimal)
//         if (source instanceof Number) {
//             // Use double comparison – zero is false, anything else true
//             double d = ((Number) source).doubleValue();
//             return d != 0.0 ? Boolean.TRUE : Boolean.FALSE;
//         }
//         // Atomic types
//         if (source instanceof AtomicBoolean)
//             return ((AtomicBoolean) source).get();
//         if (source instanceof AtomicInteger)
//             return ((AtomicInteger) source).get() != 0;
//         if (source instanceof AtomicLong)
//             return ((AtomicLong) source).get() != 0L;
//         // Character – recognise common truthy/falsy characters
//         if (source instanceof Character) {
//             char c = ((Character) source).charValue();
//             if (c == 'T' || c == 't' || c == 'Y' || c == 'y' || c == '1')
//                 return Boolean.TRUE;
//             if (c == 'F' || c == 'f' || c == 'N' || c == 'n' || c == '0')
//                 return Boolean.FALSE;
//             throw new ConversionException("Character '" + c + "' cannot be converted to Boolean");
//         }
//         // Collections – empty = false, non‑empty = true
//         if (source instanceof Collection<?>)
//             return !((Collection<?>) source).isEmpty();
//         // Maps – same rule as collections
//         if (source instanceof Map<?, ?>)
//             return !((Map<?, ?>) source).isEmpty();
//         // Arrays – use reflection to get length
//         if (source.getClass().isArray())
//             return java.lang.reflect.Array.getLength(source) != 0;
//         // Anything else is not supported – return null (tri‑state)
//         return null;
//     }

//     @Test
//     void convertNullReturnsNull() {
//         // given
//         Object input = null;
//         // when
//         Boolean result = Converter.convertToBoolean(input);
//         // then
//         assertNull(result, "Converting null should yield null");
//     }

//     @Test
//     void convertBooleanPassesThrough() {
//         // given
//         Boolean trueVal = Boolean.TRUE;
//         Boolean falseVal = Boolean.FALSE;
//         // when
//         Boolean resultTrue = Converter.convertToBoolean(trueVal);
//         Boolean resultFalse = Converter.convertToBoolean(falseVal);
//         // then
//         assertEquals(Boolean.TRUE, resultTrue);
//         assertEquals(Boolean.FALSE, resultFalse);
//     }

//     @Test
//     void convertStringTrueFalseVariants() {
//         // given
//         String[] trueStrings = { "true", "TRUE", "True", "yes", "YES", "1", "on", "ON" };
//         String[] falseStrings = { "false", "FALSE", "False", "no", "NO", "0", "off", "OFF" };
//         // when / then
//         for (String s : trueStrings) {
//             assertEquals(Boolean.TRUE, Converter.convertToBoolean(s), "String '" + s + "' should be converted to Boolean.TRUE");
//         }
//         for (String s : falseStrings) {
//             assertEquals(Boolean.FALSE, Converter.convertToBoolean(s), "String '" + s + "' should be converted to Boolean.FALSE");
//         }
//     }

//     @Test
//     void convertNumericZeroOne() {
//         // given
//         Integer one = 1;
//         Integer zero = 0;
//         Long longOne = 1L;
//         Long longZero = 0L;
//         Double doubleOne = 1.0;
//         Double doubleZero = 0.0;
//         BigDecimal bdOne = new BigDecimal("1");
//         BigDecimal bdZero = new BigDecimal("0");
//         BigInteger biOne = BigInteger.ONE;
//         BigInteger biZero = BigInteger.ZERO;
//         // when / then
//         assertEquals(Boolean.TRUE, Converter.convertToBoolean(one));
//         assertEquals(Boolean.FALSE, Converter.convertToBoolean(zero));
//         assertEquals(Boolean.TRUE, Converter.convertToBoolean(longOne));
//         assertEquals(Boolean.FALSE, Converter.convertToBoolean(longZero));
//         assertEquals(Boolean.TRUE, Converter.convertToBoolean(doubleOne));
//         assertEquals(Boolean.FALSE, Converter.convertToBoolean(doubleZero));
//         assertEquals(Boolean.TRUE, Converter.convertToBoolean(bdOne));
//         assertEquals(Boolean.FALSE, Converter.convertToBoolean(bdZero));
//         assertEquals(Boolean.TRUE, Converter.convertToBoolean(biOne));
//         assertEquals(Boolean.FALSE, Converter.convertToBoolean(biZero));
//     }

//     @Test
//     void convertAtomicBoolean() {
//         // given
//         AtomicBoolean atomicTrue = new AtomicBoolean(true);
//         AtomicBoolean atomicFalse = new AtomicBoolean(false);
//         // when
//         Boolean resultTrue = Converter.convertToBoolean(atomicTrue);
//         Boolean resultFalse = Converter.convertToBoolean(atomicFalse);
//         // then
//         assertEquals(Boolean.TRUE, resultTrue);
//         assertEquals(Boolean.FALSE, resultFalse);
//     }

//     @Test
//     void convertUnsupportedObjectReturnsNull() {
//         // given
//         Object unknown = new Object();
//         // when
//         Boolean result = Converter.convertToBoolean(unknown);
//         // then
//         assertNull(result, "Conversion of an unsupported type should return null");
//     }

    /**
     * VALID CONVERSIONS – expected Boolean result (including null) **
     */
//     @ParameterizedTest(name = "[{index}] convertToBoolean({0}) => {1}")
//     @MethodSource("validBooleanConversions")
//     void convertValid(Object input, Boolean expected) {
//         assertEquals(expected, Converter.convertToBoolean(input));
//     }

    /**
     * INVALID / UNSUPPORTED CONVERSIONS – expected ConversionException **
     */
//     @ParameterizedTest(name = "[{index}] convertToBoolean({0}) throws {1}")
//     @MethodSource("invalidBooleanConversions")
//     void convertInvalid(Object input, Class<? extends Throwable> expectedException) {
//         assertThrows(expectedException, () -> Converter.convertToBoolean(input));
//     }
}