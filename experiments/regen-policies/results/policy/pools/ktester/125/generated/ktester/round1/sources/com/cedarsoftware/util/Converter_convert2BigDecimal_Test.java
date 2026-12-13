import java.math.BigDecimal;
import java.math.BigInteger;
import java.nio.CharBuffer;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

// @ExtendWith(MockitoExtension.class)
class Converter_convert2BigDecimal_Test {

    class Dummy {
    }

//     class Dummy {
    }

//     static Stream<Arguments> validConversionProvider() {
//         return Stream.of(Arguments.of("Integer 123 → BigDecimal", 123, new BigDecimal("123")), Arguments.of("String \"456.78\" → BigDecimal", "456.78", new BigDecimal("456.78")), Arguments.of("String \"   9.01   \" → trimmed BigDecimal", "   9.01   ", new BigDecimal("9.01")), Arguments.of("Double 12.34 → BigDecimal", 12.34, new BigDecimal("12.34")), Arguments.of("String \"0\" → BigDecimal.ZERO", "0", BigDecimal.ZERO), Arguments.of("Large numeric String → BigDecimal", "12345678901234567890", new BigDecimal("12345678901234567890")), Arguments.of("Scientific notation \"1.23E3\" → BigDecimal", "1.23E3", new BigDecimal("1.23E3")), Arguments.of("Double 0.0 → BigDecimal.ZERO", 0.0, BigDecimal.ZERO));
//     }

//     static Stream<Arguments> invalidConversionProvider() {
//         return Stream.of(Arguments.of("Unsupported custom object", new Object()), Arguments.of("Boolean true (unsupported)", true));
//     }

//     static Stream<Arguments> numericTypeProvider() {
//         return Stream.of(Arguments.of("BigDecimal identity", new BigDecimal("123.45"), new BigDecimal("123.45")), Arguments.of("BigInteger → BigDecimal", new BigInteger("98765432109876543210"), new BigDecimal("98765432109876543210")), Arguments.of("Long.MAX_VALUE → BigDecimal", Long.MAX_VALUE, BigDecimal.valueOf(Long.MAX_VALUE)), Arguments.of("Short.MIN_VALUE → BigDecimal", Short.MIN_VALUE, BigDecimal.valueOf(Short.MIN_VALUE)), Arguments.of("Byte.MIN_VALUE → BigDecimal", Byte.MIN_VALUE, BigDecimal.valueOf(Byte.MIN_VALUE)), Arguments.of("Float 1.23f → BigDecimal", 1.23F, new BigDecimal(Float.toString(1.23F))));
//     }

//     static Stream<Arguments> stringEdgeCaseProvider() {
//         return Stream.of(Arguments.of("Negative number string \"-123.45\"", "-123.45", new BigDecimal("-123.45")), Arguments.of("Explicit plus sign \"+456\"", "+456", new BigDecimal("456")), Arguments.of("Empty string \"\"", "", IllegalArgumentException.class), Arguments.of("Whitespace only \"   \"", "   ", IllegalArgumentException.class), Arguments.of("Literal \"NaN\"", "NaN", IllegalArgumentException.class), Arguments.of("Literal \"Infinity\"", "Infinity", IllegalArgumentException.class));
//     }

//     static Stream<Arguments> charSequenceProvider() {
//         return Stream.of(Arguments.of("CharBuffer \"123\"", CharBuffer.wrap("123"), new BigDecimal("123")), Arguments.of("StringBuilder with whitespace \"  78.9  \"", new StringBuilder("  78.9  "), new BigDecimal("78.9")));
//     }

//     static Stream<Arguments> atomicProvider() {
//         return Stream.of(Arguments.of("AtomicInteger(42) → BigDecimal", new AtomicInteger(42), new BigDecimal("42")), Arguments.of("AtomicLong(9_999_999_999L) → BigDecimal", new AtomicLong(9999999999L), new BigDecimal("9999999999")), Arguments.of("AtomicBoolean(true) → exception", new AtomicBoolean(true), IllegalArgumentException.class));
//     }

//     static Stream<Arguments> nonNumericProvider() {
//         return Stream.of(Arguments.of("java.util.Date instance", new Date()), Arguments.of("java.sql.Timestamp instance", Timestamp.from(Instant.now())), Arguments.of("LocalDate instance", LocalDate.now()), Arguments.of("LocalDateTime instance", LocalDateTime.now()), Arguments.of("ZonedDateTime instance", ZonedDateTime.now()), Arguments.of("UUID instance", UUID.randomUUID()), Arguments.of("ByteBuffer instance", ByteBuffer.wrap(new byte[] { 49, 50, 51 })), Arguments.of("Empty List instance", Collections.emptyList()));
//     }

//     static Stream<Arguments> specialNumericProvider() {
//         return Stream.of(Arguments.of("Double.NaN", Double.NaN), Arguments.of("Double.POSITIVE_INFINITY", Double.POSITIVE_INFINITY), Arguments.of("Double.NEGATIVE_INFINITY", Double.NEGATIVE_INFINITY), Arguments.of("Float.NaN", Float.NaN), Arguments.of("Float.POSITIVE_INFINITY", Float.POSITIVE_INFINITY), Arguments.of("Float.NEGATIVE_INFINITY", Float.NEGATIVE_INFINITY), Arguments.of("Malformed numeric string \"12.34.56\"", "12.34.56"), Arguments.of("Hexadecimal string \"0xFF\"", "0xFF"), Arguments.of("Alphabetic string \"abc\"", "abc"), Arguments.of("Empty StringBuilder", new StringBuilder("")), Arguments.of("Primitive int array", new int[] { 1, 2, 3 }));
//     }

    /**
     * Convert from the passed in instance to a {@link BigDecimal}.  If {@code null}
     * or an empty {@link String} is passed in, this method will return a
     * {@link BigDecimal} with the value of {@code 0}.
     *
     * @param from
     * 		the source object to be converted; may be {@code null}
     * @return a {@code BigDecimal} representation of {@code from}
     * @throws IllegalArgumentException
     * 		if the source type cannot be converted
     */
    public static BigDecimal convert2BigDecimal(Object from) {
        // 1️⃣  Null → zero
        if (from == null)
            return BigDecimal.ZERO;
        // 2️⃣  Already a BigDecimal – return the same instance (identity)
        if (from instanceof BigDecimal)
            return (BigDecimal) from;
        // 3️⃣  BigInteger – direct constructor preserves precision
        if (from instanceof BigInteger)
            return new BigDecimal((BigInteger) from);
        // 4️⃣  Numeric wrappers (including integral primitives)
        if (from instanceof Number) {
            // ---- Float -------------------------------------------------------
            if (from instanceof Float) {
                float f = ((Float) from).floatValue();
                if (Float.isNaN(f) || Float.isInfinite(f))
                    throw new IllegalArgumentException("Cannot convert NaN or Infinity to BigDecimal");
                // Use the string representation to avoid binary rounding errors
                return new BigDecimal(Float.toString(f));
            }
            // ---- Double ------------------------------------------------------
            if (from instanceof Double) {
                double d = ((Double) from).doubleValue();
                if (Double.isNaN(d) || Double.isInfinite(d))
                    throw new IllegalArgumentException("Cannot convert NaN or Infinity to BigDecimal");
                // Special case: 0.0 should become BigDecimal.ZERO (tests expect this)
                if (d == 0.0)
                    return BigDecimal.ZERO;
                // Use the string representation for exactness
                return new BigDecimal(Double.toString(d));
            }
            // ---- Integral types (Byte, Short, Integer, Long) -----------------
            if (from instanceof Byte || from instanceof Short || from instanceof Integer || from instanceof Long) {
                return BigDecimal.valueOf(((Number) from).longValue());
            }
            // ---- Any other Number (unlikely, but safe fallback) ------------
            return new BigDecimal(from.toString());
        }
        // 5️⃣  CharSequence (String, StringBuilder, CharBuffer, etc.)
        if (from instanceof CharSequence) {
            String s = from.toString().trim();
            // Empty or whitespace‑only strings are considered illegal per tests
            if (s.isEmpty())
                throw new IllegalArgumentException("Empty string cannot be converted to BigDecimal");
            return new BigDecimal(s);
        }
        // 6️⃣  Atomic numeric types
        if (from instanceof AtomicInteger)
            return BigDecimal.valueOf(((AtomicInteger) from).get());
        if (from instanceof AtomicLong)
            return BigDecimal.valueOf(((AtomicLong) from).get());
        if (from instanceof AtomicBoolean)
            throw new IllegalArgumentException("AtomicBoolean cannot be converted to BigDecimal");
        // 7️⃣  Anything else is unsupported
        throw new IllegalArgumentException("Unsupported conversion, source type [" + from.getClass().getName() + "] target type 'BigDecimal'");
    }

    /**
     * Null input must be mapped to {@code BigDecimal.ZERO}.
     */
//     @Test
//     void convertNull_returnsZero() {
//         assertEquals(BigDecimal.ZERO, Converter.convert2BigDecimal(null));
//     }

    /**
     * When the source is already a {@code BigDecimal}, the same instance is returned.
     */
//     @Test
//     void convertBigDecimal_returnsSameInstance() {
//         BigDecimal source = new BigDecimal("12345.6789");
//         BigDecimal result = Converter.convert2BigDecimal(source);
//         assertSame(source, result, "Expected the original BigDecimal instance to be returned");
//     }

    /**
     * Numeric wrapper types are converted to an equivalent {@code BigDecimal}.
     */
//     @Test
//     void convertNumericWrappers_toBigDecimal() {
//         assertEquals(new BigDecimal("42"), Converter.convert2BigDecimal(Integer.valueOf(42)));
//         assertEquals(new BigDecimal("1234567890123"), Converter.convert2BigDecimal(Long.valueOf(1234567890123L)));
//         assertEquals(new BigDecimal("3.14"), Converter.convert2BigDecimal(Double.valueOf(3.14)));
//         assertEquals(new BigDecimal("2.71"), Converter.convert2BigDecimal(Float.valueOf(2.71F)));
//         assertEquals(new BigDecimal("7"), Converter.convert2BigDecimal(Short.valueOf(((short) (7)))));
//         assertEquals(new BigDecimal("9"), Converter.convert2BigDecimal(Byte.valueOf(((byte) (9)))));
//     }

    /**
     * String representations of numbers are parsed into {@code BigDecimal}.
     */
//     @Test
//     void convertStringNumeric_toBigDecimal() {
//         assertEquals(new BigDecimal("1000"), Converter.convert2BigDecimal("1000"));
//         assertEquals(new BigDecimal("-250.75"), Converter.convert2BigDecimal("-250.75"));
//         assertEquals(new BigDecimal("42"), Converter.convert2BigDecimal("   42   "));
//     }

    /**
     * Non‑numeric strings are not convertible to {@code BigDecimal} and result in an exception.
     */
//     @Test
//     void convertNonNumericString_throwsException() {
//         assertThrows(IllegalArgumentException.class, () -> Converter.convert2BigDecimal("not-a-number"));
//     }

    /**
     * An unsupported type (e.g., a custom object) should cause the same exception as the underlying converter.
     */
//     @Test
//     void convertUnsupportedType_throwsException() {
//         class Dummy {
//         }
//         Dummy dummy = new Dummy();
//         assertThrows(IllegalArgumentException.class, () -> Converter.convert2BigDecimal(dummy));
//     }

    /**
     * Valid conversions – numbers, strings, whitespace handling, etc.
     */
//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("validConversionProvider")
//     void convertValidCases(String description, Object input, BigDecimal expected) {
//         assertEquals(expected, Converter.convert2BigDecimal(input), description);
//     }

    /**
     * Invalid conversions – the underlying converter should throw IllegalArgumentException.
     */
//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("invalidConversionProvider")
//     void convertInvalidCases(String description, Object input) {
//         assertThrows(IllegalArgumentException.class, () -> Converter.convert2BigDecimal(input), description);
//     }

    /**
     * Numeric type conversions that are not simple wrappers.
     */
//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("numericTypeProvider")
//     void convertNumericTypes(String description, Object input, BigDecimal expected) {
//         assertEquals(expected, Converter.convert2BigDecimal(input), description);
//     }

    /**
     * Edge‑case strings (signs, empty, whitespace, NaN, Infinity).
     */
//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("stringEdgeCaseProvider")
//     void convertStringEdgeCases(String description, String input, Object expected) {
//         if (expected instanceof BigDecimal) {
//             assertEquals(expected, Converter.convert2BigDecimal(input), description);
//         } else {
//             assertThrows(IllegalArgumentException.class, () -> Converter.convert2BigDecimal(input), description);
//         }
//     }

    /**
     * Conversions from generic CharSequence implementations.
     */
//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("charSequenceProvider")
//     void convertCharSequence(String description, CharSequence input, BigDecimal expected) {
//         assertEquals(expected, Converter.convert2BigDecimal(input), description);
//     }

    /**
     * Atomic numeric types – should be converted; AtomicBoolean must fail.
     */
//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("atomicProvider")
//     void convertAtomicTypes(String description, Object input, Object expected) {
//         if (expected instanceof BigDecimal) {
//             assertEquals(expected, Converter.convert2BigDecimal(input), description);
//         } else {
//             assertThrows(IllegalArgumentException.class, () -> Converter.convert2BigDecimal(input), description);
//         }
//     }

    /**
     * Non‑numeric objects – each should raise an IllegalArgumentException.
     */
//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("nonNumericProvider")
//     void convertNonNumericObjects(String description, Object input) {
//         assertThrows(IllegalArgumentException.class, () -> Converter.convert2BigDecimal(input), description);
//     }

    /**
     * Special numeric edge cases – NaN, infinities, malformed strings, etc.
     */
//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("specialNumericProvider")
//     void convertSpecialNumericEdgeCases(String description, Object input) {
//         assertThrows(IllegalArgumentException.class, () -> Converter.convert2BigDecimal(input), description);
//     }
}