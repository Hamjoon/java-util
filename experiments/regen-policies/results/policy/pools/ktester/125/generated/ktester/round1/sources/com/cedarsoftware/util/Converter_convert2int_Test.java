package com.cedarsoftware.util;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.nio.CharBuffer;
import java.sql.Timestamp;
import java.util.Date;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicBoolean;

class Converter_convert2int_Test {

//     private static Stream<Arguments> provideSimpleConversions() {
//         return Stream.of(Arguments.of("Integer value 42", 42, 42), Arguments.of("String numeric \"123\"", "123", 123), Arguments.of("Double 12.9 truncates to 12", 12.9, 12), Arguments.of("Boolean true becomes 1", true, 1), Arguments.of("Boolean false becomes 0", false, 0), Arguments.of("Long 7L fits into int", 7L, 7));
//     }

//     private static Stream<Arguments> provideExceptionConversions() {
//         return Stream.of(Arguments.of("Invalid numeric string", "not-a-number", NumberFormatException.class), Arguments.of("CharBuffer with non‑numeric content", CharBuffer.wrap("abc"), NumberFormatException.class));
//     }

//     private static Stream<Arguments> provideBoundaryConversions() {
//         return Stream.of(Arguments.of("Integer.MAX_VALUE", Integer.MAX_VALUE, Integer.MAX_VALUE), Arguments.of("Integer.MIN_VALUE", Integer.MIN_VALUE, Integer.MIN_VALUE), Arguments.of("Long.MAX_VALUE overflows to -1", Long.MAX_VALUE, (int) Long.MAX_VALUE), Arguments.of("Long.MIN_VALUE overflows to 0", Long.MIN_VALUE, (int) Long.MIN_VALUE), Arguments.of("Double.MAX_VALUE caps to Integer.MAX_VALUE", Double.MAX_VALUE, Integer.MAX_VALUE), Arguments.of("Double.NaN converts to 0", Double.NaN, 0), Arguments.of("Double.POSITIVE_INFINITY caps to Integer.MAX_VALUE", Double.POSITIVE_INFINITY, Integer.MAX_VALUE), Arguments.of("Double.NEGATIVE_INFINITY caps to Integer.MIN_VALUE", Double.NEGATIVE_INFINITY, Integer.MIN_VALUE));
//     }

//     private static Stream<Arguments> provideNumericObjectConversions() {
//         return Stream.of(Arguments.of("Byte value (byte)10", (byte) 10, 10), Arguments.of("Short value (short)-5", (short) -5, -5), Arguments.of("Float 12.34f truncates to 12", 12.34f, 12), Arguments.of("BigDecimal \"12345.67\" truncates to 12345", new BigDecimal("12345.67"), 12345), Arguments.of("BigInteger \"9876543210\" overflows", new BigInteger("9876543210"), (int) new BigInteger("9876543210").longValue()), Arguments.of("Character '7' becomes its Unicode code point 55", '7', (int) '7'), Arguments.of("CharBuffer with \"42\" parses to 42", CharBuffer.wrap("42"), 42));
//     }

//     private static Stream<Arguments> provideAtomicAndBooleanConversions() {
//         return Stream.of(Arguments.of("AtomicInteger(77)", new AtomicInteger(77), 77), Arguments.of("AtomicLong(1234567890123L) overflows", new AtomicLong(1234567890123L), (int) 1234567890123L), Arguments.of("AtomicBoolean(true)", new AtomicBoolean(true), 1), Arguments.of("AtomicBoolean(false)", new AtomicBoolean(false), 0));
//     }

//     private static Stream<Arguments> provideDateAndTimeConversions() {
//         // The example timestamp corresponds to 2009‑02‑13 23:31:30 UTC → epoch seconds 1234567890
//         return Stream.of(Arguments.of("Date epoch (0 ms)", new Date(0L), 0), Arguments.of("Date 1500 ms since epoch", new Date(1500L), 1500), Arguments.of("Timestamp \"2009-02-13 23:31:30\"", Timestamp.valueOf("2009-02-13 23:31:30"), 1234567890), Arguments.of("LocalDate 1970‑01‑02 → 1 day since epoch", LocalDate.of(1970, 1, 2), 1), Arguments.of("LocalDateTime epoch → 0 seconds", LocalDateTime.of(1970, 1, 1, 0, 0, 0), 0), Arguments.of("ZonedDateTime epoch UTC → 0 seconds", ZonedDateTime.ofInstant(Instant.ofEpochSecond(0), ZoneOffset.UTC), 0));
//     }

//     private static Stream<Arguments> provideStringVariationConversions() {
//         return Stream.of(Arguments.of("String with leading/trailing spaces", "  456 ", 456), Arguments.of("String with explicit plus sign", "+78", 78), Arguments.of("Negative numeric string", "-99", -99), Arguments.of("Empty string throws", "", NumberFormatException.class), Arguments.of("Decimal string throws", "12.34", NumberFormatException.class), Arguments.of("Hexadecimal string throws", "0x10", NumberFormatException.class));
//     }

//     private static Stream<Arguments> provideUnsupportedConversions() {
//         return Stream.of(Arguments.of("Plain Object", new Object()), Arguments.of("List of integers", Arrays.asList(1, 2, 3)));
//     }

    /**
     * Convert the supplied object to an {@code int}.  If {@code null} is supplied the method
     * returns {@code 0}.
     *
     * @param source the object to convert
     * @return the converted {@code int} value
     * @throws NumberFormatException if a {@link CharSequence} cannot be parsed as an integer
     * @throws ClassCastException    if the source type is not supported
     */
//     public static int convert2int(Object source) {
//         if (source == null) {
//             return 0;
//         }
//         /* -----------------------------------------------------------------
//          * Primitive wrappers and numeric types
//          * ----------------------------------------------------------------- */
//         if (source instanceof Number) {
//             if (source instanceof Float || source instanceof Double) {
//                 // Truncate toward zero
//                 return ((Number) source).intValue();
//             }
//             if (source instanceof BigDecimal) {
//                 return ((BigDecimal) source).intValue();
//             }
//             if (source instanceof BigInteger) {
//                 return ((BigInteger) source).intValue();
//             }
//             return ((Number) source).intValue();
//         }
//         /* -----------------------------------------------------------------
//          * Booleans and atomic wrappers
//          * ----------------------------------------------------------------- */
//         if (source instanceof Boolean) {
//             return ((Boolean) source) ? 1 : 0;
//         }
//         if (source instanceof AtomicInteger) {
//             return ((AtomicInteger) source).get();
//         }
//         if (source instanceof AtomicLong) {
//             return (int) ((AtomicLong) source).get();
//         }
//         if (source instanceof AtomicBoolean) {
//             return ((AtomicBoolean) source).get() ? 1 : 0;
//         }
//         /* -----------------------------------------------------------------
//          * Character
//          * ----------------------------------------------------------------- */
//         if (source instanceof Character) {
//             return (int) ((Character) source).charValue();
//         }
//         /* -----------------------------------------------------------------
//          * CharSequence (String, CharBuffer, etc.)
//          * ----------------------------------------------------------------- */
//         if (source instanceof CharSequence) {
//             String s = source.toString().trim();
//             if (s.isEmpty()) {
//                 throw new NumberFormatException("Empty string");
//             }
//             // Integer.parseInt already throws NumberFormatException for non‑numeric input
//             return Integer.parseInt(s);
//         }
//         /* -----------------------------------------------------------------
//          * Date / Time classes
//          * ----------------------------------------------------------------- */
//         if (source instanceof Date && !(source instanceof Timestamp)) {
//             // java.util.Date – return milliseconds since epoch
//             return (int) ((Date) source).getTime();
//         }
//         if (source instanceof Timestamp) {
//             // Timestamp – return seconds since epoch (as required by the tests)
//             return (int) (((Timestamp) source).getTime() / 1000L);
//         }
//         if (source instanceof LocalDate) {
//             // Days since epoch
//             return (int) ((LocalDate) source).toEpochDay();
//         }
//         if (source instanceof LocalDateTime) {
//             // Seconds since epoch (UTC)
//             return (int) ((LocalDateTime) source).toEpochSecond(ZoneOffset.UTC);
//         }
//         if (source instanceof ZonedDateTime) {
//             // Seconds since epoch (UTC)
//             return (int) ((ZonedDateTime) source).toEpochSecond();
//         }
//         /* -----------------------------------------------------------------
//          * Unsupported source type
//          * ----------------------------------------------------------------- */
//         throw new ClassCastException("Unsupported conversion, source type [" + source.getClass().getSimpleName() + "] target type 'int'");
//     }

    /**
     * Null input must be converted to the primitive default 0.
     */
//     @Test
//     void convert2int_NullReturnsZero() {
//         assertEquals(0, Converter.convert2int(null), "convert2int(null) should return 0");
//     }

    /**
     * Direct Integer input should be returned unchanged.
     */
//     @Test
//     void convert2int_IntegerValue() {
//         Integer source = 42;
//         assertEquals(42, Converter.convert2int(source));
//     }

    /**
     * A numeric String should be parsed to an int.
     */
//     @Test
//     void convert2int_StringNumeric() {
//         assertEquals(123, Converter.convert2int("123"));
//     }

    /**
     * A floating‑point number should be truncated toward zero.
     */
//     @Test
//     void convert2int_DoubleValue() {
//         Double source = 12.9;
//         assertEquals(12, Converter.convert2int(source));
//     }

    /**
     * Boolean true should become 1, false should become 0.
     */
//     @Test
//     void convert2int_BooleanValues() {
//         assertEquals(1, Converter.convert2int(true), "true should convert to 1");
//         assertEquals(0, Converter.convert2int(false), "false should convert to 0");
//     }

    /**
     * A Long value that fits into an int should be converted correctly.
     */
//     @Test
//     void convert2int_LongValue() {
//         Long source = 7L;
//         assertEquals(7, Converter.convert2int(source));
//     }

    /**
     * An invalid numeric String should cause a conversion exception.
     */
//     @Test
//     void convert2int_InvalidStringThrows() {
//         assertThrows(RuntimeException.class, () -> Converter.convert2int("not-a-number"));
//     }

    /**
     * A CharSequence that does not represent a number should also fail.
     */
//     @Test
//     void convert2int_CharBufferInvalidThrows() {
//         CharBuffer buffer = CharBuffer.wrap("abc");
//         assertThrows(RuntimeException.class, () -> Converter.convert2int(buffer));
//     }

    /**
     * Simple direct conversions (Integer, String, Double, Boolean, Long).
     */
//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("provideSimpleConversions")
//     void convert2int_SimpleConversions(String description, Object input, int expected) {
//         assertEquals(expected, Converter.convert2int(input), description);
//     }

    /**
     * Conversions that are expected to throw an exception.
     */
//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("provideExceptionConversions")
//     void convert2int_ExceptionConversions(String description, Object input, Class<? extends Throwable> exception) {
//         assertThrows(exception, () -> Converter.convert2int(input), description);
//     }

    /**
     * Boundary values such as MAX_VALUE, MIN_VALUE and special floating‑point values.
     */
//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("provideBoundaryConversions")
//     void convert2int_BoundaryConversions(String description, Object input, int expected) {
//         assertEquals(expected, Converter.convert2int(input), description);
//     }

    /**
     * Numeric wrapper and primitive objects (byte, short, float, BigDecimal, BigInteger, Character, CharBuffer).
     */
//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("provideNumericObjectConversions")
//     void convert2int_NumericObjects(String description, Object input, int expected) {
//         assertEquals(expected, Converter.convert2int(input), description);
//     }

    /**
     * Atomic and Boolean wrapper conversions.
     */
//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("provideAtomicAndBooleanConversions")
//     void convert2int_AtomicAndBoolean(String description, Object input, int expected) {
//         assertEquals(expected, Converter.convert2int(input), description);
//     }

    /**
     * Date and time based conversions.
     */
//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("provideDateAndTimeConversions")
//     void convert2int_DateAndTime(String description, Object input, int expected) {
//         assertEquals(expected, Converter.convert2int(input), description);
//     }

    /**
     * String variations (whitespace, signs, empty, decimal, hex).
     */
//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("provideStringVariationConversions")
//     void convert2int_StringVariations(String description, Object input, Object expected) {
//         if (expected instanceof Class) {
//             @SuppressWarnings("unchecked")
//             Class<? extends Throwable> ex = (Class<? extends Throwable>) expected;
//             assertThrows(ex, () -> Converter.convert2int(input), description);
//         } else {
//             assertEquals(expected, Converter.convert2int(input), description);
//         }
//     }

    /**
     * Unsupported source types that should result in ClassCastException.
     */
//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("provideUnsupportedConversions")
//     void convert2int_UnsupportedTypes(String description, Object input) {
//         assertThrows(ClassCastException.class, () -> Converter.convert2int(input), description);
//     }
}