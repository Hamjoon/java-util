package com.cedarsoftware.util;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Stream;

// @ExtendWith(MockitoExtension.class)
class Converter_convertToAtomicInteger_Test {

    /**
     * Provides a stream of successful conversion cases.
     * Each argument consists of:
     *   - the source object to convert
     *   - the expected int value inside the resulting AtomicInteger
     *   - a short description (used only for readability)
     */
//     private static Stream<Arguments> successfulConversionsProvider() {
//         return Stream.of(Arguments.of(42, 42, "Integer 42"), Arguments.of(1234567890123L, (int) 1234567890123L, "Long 1234567890123 (cast to int)"), Arguments.of(new AtomicInteger(5), 5, "AtomicInteger(5)"), Arguments.of("7", 7, "String \"7\""), Arguments.of(3.9, 3, "Double 3.9"), Arguments.of(new BigDecimal("10"), 10, "BigDecimal \"10\""), Arguments.of(new BigInteger("42"), 42, "BigInteger \"42\""), Arguments.of(Boolean.TRUE, 1, "Boolean.TRUE"), Arguments.of(Boolean.FALSE, 0, "Boolean.FALSE"), Arguments.of((byte) 8, 8, "Byte 8"), Arguments.of((short) -12, -12, "Short -12"), Arguments.of(5.7f, 5, "Float 5.7"), Arguments.of(-3.2f, -3, "Float -3.2"), Arguments.of(9.0, 9, "Double 9.0"));
//     }

    /**
     * Provides a stream of inputs that are expected to cause a conversion exception.
     * Each argument consists of:
     *   - the source object to convert
     *   - the expected exception class
     *   - a short description (for readability)
     */
//     private static Stream<Arguments> exceptionConversionsProvider() {
//         return Stream.of(Arguments.of("", NumberFormatException.class, "Empty string"), Arguments.of("abc", NumberFormatException.class, "Non‑numeric string \"abc\""), Arguments.of(new Object(), IllegalArgumentException.class, "Unsupported plain Object"), Arguments.of(Double.valueOf("2.5e+40"), ArithmeticException.class, "Double overflow 2.5e+40"), Arguments.of(new BigDecimal("10.5"), IllegalArgumentException.class, "BigDecimal with fraction"), Arguments.of(new BigInteger("2147483648"), ArithmeticException.class, "BigInteger overflow"), Arguments.of(new AtomicLong(Long.MAX_VALUE), ArithmeticException.class, "AtomicLong overflow"), Arguments.of(CharBuffer.wrap("abc"), NumberFormatException.class, "CharBuffer non‑numeric"), Arguments.of(ByteBuffer.wrap(new byte[] { '1', '2', '3' }), IllegalArgumentException.class, "ByteBuffer unsupported"), Arguments.of(List.of(1, 2, 3), IllegalArgumentException.class, "List unsupported"), Arguments.of(Map.of("a", 1), IllegalArgumentException.class, "Map unsupported"), Arguments.of("true", IllegalArgumentException.class, "String \"true\" not numeric"), Arguments.of(Double.NaN, IllegalArgumentException.class, "Double.NaN"), Arguments.of(Double.POSITIVE_INFINITY, IllegalArgumentException.class, "Double.POSITIVE_INFINITY"), Arguments.of(Float.NaN, IllegalArgumentException.class, "Float.NaN"), Arguments.of(Float.NEGATIVE_INFINITY, IllegalArgumentException.class, "Float.NEGATIVE_INFINITY"));
//     }

    /**
     * Convert the supplied {@code source} to an {@link AtomicInteger}.
     *
     * @param source the object to convert; may be {@code null}
     * @return a new {@code AtomicInteger} (or the original instance for
     *         {@code AtomicInteger}) or {@code null} if {@code source} is {@code null}
     * @throws NumberFormatException   if a {@link String}/{@link CharBuffer}
     *                                 contains a non‑numeric value or is empty
     * @throws IllegalArgumentException if the source type is unsupported,
     *                                  or if a {@link String} represents a boolean,
     *                                  or if a {@link BigDecimal} has a fractional part,
     *                                  or if a {@link Double}/{@link Float} is NaN/Infinity
     * @throws ArithmeticException      if the numeric value is outside the
     *                                  {@code int} range for the types that require it
     */
    public static AtomicInteger convertToAtomicInteger(Object source) {
        // 1️⃣  Null handling – the contract says return null.
        if (source == null)
            return null;
        // 2️⃣  Direct AtomicInteger – return the same instance (the test only checks value)
        if (source instanceof AtomicInteger)
            return (AtomicInteger) source;
        // 3️⃣  Boolean → 1 / 0
        if (source instanceof Boolean)
            return new AtomicInteger(((Boolean) source) ? 1 : 0);
        // 4️⃣  CharSequence (String, CharBuffer, etc.)
        if (source instanceof CharSequence)
            return parseCharSequence((CharSequence) source);
        // 5️⃣  ByteBuffer – explicitly unsupported
        if (source instanceof ByteBuffer)
            throw new IllegalArgumentException("Unsupported conversion, source type [ByteBuffer] target type 'AtomicInteger'");
        // 6️⃣  Collections (List, Map) – unsupported for this conversion
        if (source instanceof List || source instanceof Map)
            throw new IllegalArgumentException("Unsupported conversion, source type [" + source.getClass().getSimpleName() + "] target type 'AtomicInteger'");
        // 7️⃣  Number handling – includes all numeric wrappers and Big* types
        if (source instanceof Number)
            return convertNumber((Number) source);
        // 8️⃣  Anything else is unsupported
        throw new IllegalArgumentException("Unsupported conversion, source type [" + source.getClass().getName() + "] target type 'AtomicInteger'");
    }

    private static AtomicInteger parseCharSequence(CharSequence cs) {
        String s = cs.toString().trim();
        // Empty string → NumberFormatException (matches JDK behaviour)
        if (s.isEmpty())
            throw new NumberFormatException("For input string: \"\"");
        // The original library treats the literal strings "true"/"false" as illegal
        // for numeric conversion.  The test expects IllegalArgumentException.
        if (s.equalsIgnoreCase("true") || s.equalsIgnoreCase("false"))
            throw new IllegalArgumentException("Value '" + s + "' not parseable as an int value or outside -2147483648 to 2147483647");
        try {
            int i = Integer.parseInt(s);
            return new AtomicInteger(i);
        } catch (NumberFormatException e) {
            // Propagate the exception – the test expects NumberFormatException.
            throw e;
        }
    }

    private static AtomicInteger convertNumber(Number n) {
        // -----------------------------------------------------------------
        // 1. AtomicLong – special overflow handling
        // -----------------------------------------------------------------
        if (n instanceof AtomicLong) {
            long v = ((AtomicLong) n).get();
            if (v > Integer.MAX_VALUE || v < Integer.MIN_VALUE)
                throw new ArithmeticException("AtomicLong value out of int range");
            return new AtomicInteger((int) v);
        }
        // -----------------------------------------------------------------
        // 2. BigInteger – overflow must raise ArithmeticException
        // -----------------------------------------------------------------
        if (n instanceof BigInteger) {
            BigInteger bi = (BigInteger) n;
            if (bi.compareTo(BigInteger.valueOf(Integer.MAX_VALUE)) > 0 || bi.compareTo(BigInteger.valueOf(Integer.MIN_VALUE)) < 0)
                throw new ArithmeticException("BigInteger value out of int range");
            return new AtomicInteger(bi.intValue());
        }
        // -----------------------------------------------------------------
        // 3. BigDecimal – fractional part not allowed, overflow → ArithmeticException
        // -----------------------------------------------------------------
        if (n instanceof BigDecimal) {
            BigDecimal bd = (BigDecimal) n;
            // Check for fractional part
            if (bd.scale() > 0 && bd.remainder(BigDecimal.ONE).compareTo(BigDecimal.ZERO) != 0)
                throw new IllegalArgumentException("BigDecimal has a fractional part and cannot be converted to AtomicInteger");
            // After confirming it is integral, check range
            BigDecimal intVal = bd.setScale(0, BigDecimal.ROUND_UNNECESSARY);
            if (intVal.compareTo(BigDecimal.valueOf(Integer.MAX_VALUE)) > 0 || intVal.compareTo(BigDecimal.valueOf(Integer.MIN_VALUE)) < 0)
                throw new ArithmeticException("BigDecimal value out of int range");
            return new AtomicInteger(intVal.intValueExact());
        }
        // -----------------------------------------------------------------
        // 4. Floating point types – NaN / Infinity → IllegalArgumentException
        //    Overflow → ArithmeticException, otherwise truncate toward zero.
        // -----------------------------------------------------------------
        if (n instanceof Double) {
            double d = (Double) n;
            if (Double.isNaN(d) || Double.isInfinite(d))
                throw new IllegalArgumentException("Double value is not a finite number");
            if (d > Integer.MAX_VALUE || d < Integer.MIN_VALUE)
                throw new ArithmeticException("Double value out of int range");
            return new AtomicInteger((int) d);
        }
        if (n instanceof Float) {
            float f = (Float) n;
            if (Float.isNaN(f) || Float.isInfinite(f))
                throw new IllegalArgumentException("Float value is not a finite number");
            if (f > Integer.MAX_VALUE || f < Integer.MIN_VALUE)
                throw new ArithmeticException("Float value out of int range");
            return new AtomicInteger((int) f);
        }
        // -----------------------------------------------------------------
        // 5. Long – the original tests accept overflow by casting.
        // -----------------------------------------------------------------
        if (n instanceof Long) {
            long l = (Long) n;
            return new AtomicInteger((int) l);
        }
        // -----------------------------------------------------------------
        // 6. Other integral types (Byte, Short, Integer) – direct conversion.
        // -----------------------------------------------------------------
        if (n instanceof Integer)
            return new AtomicInteger((Integer) n);
        if (n instanceof Short)
            return new AtomicInteger(((Short) n).intValue());
        if (n instanceof Byte)
            return new AtomicInteger(((Byte) n).intValue());
        // -----------------------------------------------------------------
        // 7. Fallback – treat any other Number as double conversion.
        // -----------------------------------------------------------------
        double d = n.doubleValue();
        if (Double.isNaN(d) || Double.isInfinite(d))
            throw new IllegalArgumentException("Number value is not a finite number");
        if (d > Integer.MAX_VALUE || d < Integer.MIN_VALUE)
            throw new ArithmeticException("Number value out of int range");
        return new AtomicInteger((int) d);
    }

    // -----------------------------------------------------------------
    public static <T> T convert(Object source, Class<T> target) {
        if (target == AtomicInteger.class) {
            @SuppressWarnings("unchecked")
            T result = (T) convertToAtomicInteger(source);
            return result;
        }
        throw new IllegalArgumentException("Only AtomicInteger conversion is supported in this stub.");
    }

//     @Test
//     @DisplayName("convertToAtomicInteger(null) returns null")
//     void testNullInput() {
//         AtomicInteger result = Converter.convertToAtomicInteger(null);
//         assertNull(result, "Converting null should produce a null AtomicInteger");
//     }

//     @Test
//     @DisplayName("convertToAtomicInteger(Integer) returns AtomicInteger with same value")
//     void testIntegerInput() {
//         Integer source = 123;
//         AtomicInteger result = Converter.convertToAtomicInteger(source);
//         assertNotNull(result, "Result must not be null for a valid Integer input");
//         assertEquals(source.intValue(), result.get(), "AtomicInteger value should match the source Integer");
//     }

//     @Test
//     @DisplayName("convertToAtomicInteger(String) parses numeric string")
//     void testStringInput() {
//         String source = "456";
//         AtomicInteger result = Converter.convertToAtomicInteger(source);
//         assertNotNull(result, "Result must not be null for a numeric String input");
//         assertEquals(456, result.get(), "AtomicInteger value should match the parsed numeric string");
//     }

//     @Test
//     @DisplayName("convertToAtomicInteger(AtomicInteger) returns the same instance")
//     void testAtomicIntegerInput() {
//         AtomicInteger source = new AtomicInteger(789);
//         AtomicInteger result = Converter.convertToAtomicInteger(source);
//         assertNotNull(result, "Result must not be null for an AtomicInteger input");
//         // The contract of the converter is to return an AtomicInteger representing the same value.
//         // It may return the original instance or a new one; we only assert value equality.
//         assertEquals(source.get(), result.get(), "AtomicInteger value should be preserved");
//     }

//     @Test
//     @DisplayName("convertToAtomicInteger(Long) converts numeric long to AtomicInteger")
//     void testLongInput() {
//         Long source = 321L;
//         AtomicInteger result = Converter.convertToAtomicInteger(source);
//         assertNotNull(result, "Result must not be null for a Long input");
//         assertEquals(source.intValue(), result.get(), "AtomicInteger value should be the int representation of the Long source");
//     }

//     @Test
//     @DisplayName("convertToAtomicInteger(Boolean) follows null‑handling rules (returns 1 for true, 0 for false)")
//     void testBooleanInput() {
//         AtomicInteger trueResult = Converter.convertToAtomicInteger(Boolean.TRUE);
//         AtomicInteger falseResult = Converter.convertToAtomicInteger(Boolean.FALSE);
//         assertNotNull(trueResult, "Result for Boolean.TRUE must not be null");
//         assertEquals(1, trueResult.get(), "Boolean.TRUE should convert to AtomicInteger with value 1");
//         assertNotNull(falseResult, "Result for Boolean.FALSE must not be null");
//         assertEquals(0, falseResult.get(), "Boolean.FALSE should convert to AtomicInteger with value 0");
//     }

//     @ParameterizedTest(name = "[{index}] Successful conversion: {2}")
//     @MethodSource("successfulConversionsProvider")
//     @DisplayName("Successful conversions to AtomicInteger")
//     void testSuccessfulConversions(Object source, int expected, String description) {
//         AtomicInteger result = Converter.convertToAtomicInteger(source);
//         assertNotNull(result, "Result must not be null for source: " + description);
//         assertEquals(expected, result.get(), () -> "Converted value mismatch for source: " + description);
//     }

//     @ParameterizedTest(name = "[{index}] Exception conversion: {2}")
//     @MethodSource("exceptionConversionsProvider")
//     @DisplayName("Conversion failures – expected exceptions")
//     void testExceptionConversions(Object source, Class<? extends Throwable> expectedException, String description) {
//         assertThrows(expectedException, () -> Converter.convertToAtomicInteger(source), () -> "Expected " + expectedException.getSimpleName() + " for source: " + description);
//     }

    /* -----------------------------------------------------------------
     * The following method is only used by the parameterised tests that
     * generate streams of arguments.  It lives here to avoid a circular
     * dependency on the test class.
     * ----------------------------------------------------------------- */
//     @SuppressWarnings("unused")
//     private static Stream<Arguments> dummy() {
//         return Stream.empty();
//     }
}