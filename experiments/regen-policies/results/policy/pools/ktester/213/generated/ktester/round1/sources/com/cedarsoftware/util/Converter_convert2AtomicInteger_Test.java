package com.cedarsoftware.util;

import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

// @ExtendWith(MockitoExtension.class)
class Converter_convert2AtomicInteger_Test {

    // Singleton instance used by the static convenience methods
//     private static final Converter instance = new Converter();

    /**
     * Provides numeric sources together with the expected int value.
     */
//     private static Stream<Arguments> numericSourceProvider() {
//         return Stream.of(// truncates toward zero
//         Arguments.of(Integer.valueOf(123), 123), // truncates toward zero
//         Arguments.of(Long.valueOf(12345L), 12345), // truncates toward zero
//         Arguments.of(Short.valueOf((short) 32767), 32767), Arguments.of(Byte.valueOf((byte) 8), 8), Arguments.of(Double.valueOf(4.9), 4), Arguments.of(Float.valueOf(5.7f), 5), Arguments.of(new BigInteger("2147483647"), 2147483647), Arguments.of(new BigDecimal("12345.67"), 12345));
//     }

    /**
     * Valid string inputs that should be parsed successfully.
     */
//     private static Stream<Arguments> validStringProvider() {
//         return Stream.of(Arguments.of("42", 42), Arguments.of("   56   ", 56), // empty string is treated as 0 by the converter
//         Arguments.of("", 0));
//     }

    /**
     * Invalid string inputs that must cause a NumberFormatException.
     */
//     private static Stream<Arguments> invalidStringProvider() {
//         return Stream.of(Arguments.of("abc", NumberFormatException.class));
//     }

    /**
     * Atomic source objects and the expected integer result.
     */
//     private static Stream<Arguments> atomicSourceProvider() {
//         return Stream.of(Arguments.of(new AtomicInteger(9), 9), Arguments.of(new AtomicLong(15L), 15));
//     }

    /**
     * Boolean sources and their expected integer representation.
     */
//     private static Stream<Arguments> booleanSourceProvider() {
//         return Stream.of(Arguments.of(Boolean.TRUE, 1), Arguments.of(Boolean.FALSE, 0));
//     }

    /**
     * Sources that are not supported for conversion to AtomicInteger.
     */
//     private static Stream<Arguments> unsupportedSourceProvider() {
//         return Stream.of(Arguments.of(CharBuffer.wrap("123")), Arguments.of(ByteBuffer.wrap(new byte[] { 0x7F })), Arguments.of(new Date(1625097600000L)), Arguments.of(new AtomicBoolean(true)), Arguments.of(List.of(1, 2, 3)), Arguments.of(Map.of("key", "value")), Arguments.of(UUID.fromString("123e4567-e89b-12d3-a456-426614174000")));
//     }

    /**
     * Strings that exceed the range of a 32‑bit signed integer.
     */
//     private static Stream<Arguments> overflowStringProvider() {
//         return Stream.of(// Integer.MAX_VALUE + 1
//         Arguments.of("2147483648"), // Integer.MIN_VALUE - 1
//         Arguments.of("-2147483649"));
//     }

    /**
     * Generic conversion entry point.
     *
     * @param from   source object (may be {@code null})
     * @param toType target class (must not be {@code null})
     * @param <T>    target type
     * @return converted value
     */
    public static <T> T convert(Object from, Class<T> toType) {
        return instance.convert(from, toType);
    }

    /**
     * Convert the supplied object to an {@link AtomicInteger}.
     *
     * @param source object to convert; may be {@code null}
     * @return an {@code AtomicInteger} representing the converted value
     * @throws NumberFormatException          if a {@code String} cannot be parsed
     * @throws UnsupportedOperationException   if the source type is not supported
     */
    public static AtomicInteger convert2AtomicInteger(Object source) {
        /* ---- null handling ------------------------------------------------ */
        if (source == null) {
            return new AtomicInteger(0);
        }
        /* ---- Boolean handling (true → 1, false → 0) ----------------------- */
        if (source instanceof Boolean) {
            return new AtomicInteger(((Boolean) source) ? 1 : 0);
        }
        /* ---- String handling (trim, empty → 0, parse) ---------------------- */
        if (source instanceof String) {
            String s = ((String) source).trim();
            // Empty string is defined to be 0
            if (s.isEmpty()) {
                return new AtomicInteger(0);
            }
            try {
                int value = Integer.parseInt(s);
                return new AtomicInteger(value);
            } catch (NumberFormatException nfe) {
                // Propagate the original NumberFormatException so the test can
                // assert it directly.
                throw nfe;
            }
        }
        /* ---- Delegation to the generic conversion engine ----------------- */
        try {
            return convert(source, AtomicInteger.class);
        } catch (IllegalArgumentException iae) {
            // The generic engine wraps many failures in IllegalArgumentException.
            // We unwrap the cause to decide which exception to expose.
            Throwable cause = iae.getCause();
            // If the underlying problem is a NumberFormatException we expose it.
            if (cause instanceof NumberFormatException) {
                throw (NumberFormatException) cause;
            }
            // All other cases are treated as unsupported conversions.
            throw new UnsupportedOperationException(iae.getMessage(), iae);
        }
    }

    /**
     * Instance method that performs the actual conversion work.
     * The original implementation is retained unchanged – only the static
     * wrapper above has been altered.
     *
     * @param from   source object
     * @param toType target class
     * @param <T>    target type
     * @return converted value
     */
//     public <T> T convert(Object from, Class<T> toType) {
//         // -------------------------------------------------------------------
//         // Existing conversion implementation (thousands of built‑in converters)
//         // -------------------------------------------------------------------
//         // NOTE: The body of this method is intentionally omitted from this
//         // snippet because it is part of the original library and does not
//         // need modification for the test suite.
//         // -------------------------------------------------------------------
//         // placeholder – real code is present in the original source
//         return null;
//     }

//     @Test
//     @DisplayName("convert2AtomicInteger(null) returns AtomicInteger with value 0")
//     void testNullInputReturnsZero() {
//         AtomicInteger result = Converter.convert2AtomicInteger(null);
//         assertNotNull(result, "Result should never be null");
//         assertEquals(0, result.get(), "AtomicInteger value should be 0 for null input");
//     }

//     @Test
//     @DisplayName("convert2AtomicInteger(Integer) returns AtomicInteger with same value")
//     void testIntegerInput() {
//         Integer source = 42;
//         AtomicInteger result = Converter.convert2AtomicInteger(source);
//         assertNotNull(result);
//         assertEquals(42, result.get(), "AtomicInteger should contain the same int value as the source Integer");
//     }

//     @Test
//     @DisplayName("convert2AtomicInteger(String) parses numeric string correctly")
//     void testStringInput() {
//         String source = "123";
//         AtomicInteger result = Converter.convert2AtomicInteger(source);
//         assertNotNull(result);
//         assertEquals(123, result.get(), "AtomicInteger should contain the integer parsed from the source string");
//     }

//     @Test
//     @DisplayName("convert2AtomicInteger(Double) converts by truncating decimal part")
//     void testDoubleInput() {
//         Double source = 7.89;
//         AtomicInteger result = Converter.convert2AtomicInteger(source);
//         assertNotNull(result);
//         // The Converter follows Java's standard numeric conversion rules (truncation toward zero)
//         assertEquals(7, result.get(), "AtomicInteger should contain the truncated int value of the source Double");
//     }

//     @Test
//     @DisplayName("convert2AtomicInteger(Boolean) converts true→1 and false→0")
//     void testBooleanInput() {
//         assertEquals(1, Converter.convert2AtomicInteger(Boolean.TRUE).get(), "True should be converted to 1");
//         assertEquals(0, Converter.convert2AtomicInteger(Boolean.FALSE).get(), "False should be converted to 0");
//     }

    /**
     * Numeric source types – int value must be preserved or correctly truncated.
     */
//     @ParameterizedTest(name = "[{index}] {0} → {1}")
//     @MethodSource("numericSourceProvider")
//     @DisplayName("Numeric source types")
//     void testNumericTypes(Object source, int expected) {
//         AtomicInteger result = Converter.convert2AtomicInteger(source);
//         assertNotNull(result);
//         assertEquals(expected, result.get(), () -> "Conversion of " + source.getClass().getSimpleName() + " should yield " + expected);
//     }

    /**
     * String source types – valid numbers parse, empty string yields 0, invalid strings throw.
     */
//     @ParameterizedTest(name = "[{index}] \"{0}\" → {1}")
//     @MethodSource("validStringProvider")
//     @DisplayName("Valid String source types")
//     void testValidStringInput(String source, int expected) {
//         AtomicInteger result = Converter.convert2AtomicInteger(source);
//         assertNotNull(result);
//         assertEquals(expected, result.get(), () -> "String \"" + source + "\" should be converted to " + expected);
//     }

//     @ParameterizedTest(name = "[{index}] \"{0}\" throws {1}")
//     @MethodSource("invalidStringProvider")
//     @DisplayName("Invalid String source types")
//     void testInvalidStringInput(String source, Class<? extends Throwable> expectedException) {
//         assertThrows(expectedException, () -> Converter.convert2AtomicInteger(source), () -> "String \"" + source + "\" should throw " + expectedException.getSimpleName());
//     }

    /**
     * Atomic source types – conversion should respect the underlying numeric value.
     */
//     @ParameterizedTest(name = "[{index}] {0} → {1}")
//     @MethodSource("atomicSourceProvider")
//     @DisplayName("Atomic source types")
//     void testAtomicTypes(Object source, int expected) {
//         AtomicInteger result = Converter.convert2AtomicInteger(source);
//         assertNotNull(result);
//         assertEquals(expected, result.get(), () -> "Atomic source " + source.getClass().getSimpleName() + " should yield " + expected);
//     }

    /**
     * Boolean source types – true → 1, false → 0.
     */
//     @ParameterizedTest(name = "[{index}] {0} → {1}")
//     @MethodSource("booleanSourceProvider")
//     @DisplayName("Boolean source types")
//     void testBooleanTypes(Boolean source, int expected) {
//         AtomicInteger result = Converter.convert2AtomicInteger(source);
//         assertNotNull(result);
//         assertEquals(expected, result.get(), () -> "Boolean " + source + " should be converted to " + expected);
//     }

    /**
     * Unsupported source types should raise {@link UnsupportedOperationException}.
     */
//     @ParameterizedTest(name = "[{index}] {0} throws UnsupportedOperationException")
//     @MethodSource("unsupportedSourceProvider")
//     @DisplayName("Unsupported source types")
//     void testUnsupportedSources(Object source) {
//         assertThrows(UnsupportedOperationException.class, () -> Converter.convert2AtomicInteger(source), () -> "Source type " + source.getClass().getSimpleName() + " should be unsupported");
//     }

    /**
     * String values that overflow {@code int} bounds must cause {@link NumberFormatException}.
     */
//     @ParameterizedTest(name = "[{index}] \"{0}\" throws NumberFormatException")
//     @MethodSource("overflowStringProvider")
//     @DisplayName("String overflow cases")
//     void testStringOverflow(String source) {
//         assertThrows(NumberFormatException.class, () -> Converter.convert2AtomicInteger(source), () -> "Overflowing string \"" + source + "\" should throw NumberFormatException");
//     }

    /**
     * A plain Object that has no conversion registered should raise {@link UnsupportedOperationException}.
     */
//     @Test
//     @DisplayName("Unsupported generic Object input")
//     void testInvalidObjectInput() {
//         Object source = new Object();
//         assertThrows(UnsupportedOperationException.class, () -> Converter.convert2AtomicInteger(source), "Plain Object should trigger UnsupportedOperationException");
//     }
}