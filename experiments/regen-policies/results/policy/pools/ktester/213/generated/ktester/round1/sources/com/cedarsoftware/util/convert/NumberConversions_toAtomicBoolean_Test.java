package com.cedarsoftware.util.convert;

// @ExtendWith(MockitoExtension.class)
class NumberConversions_toAtomicBoolean_Test {

    /**
     * Shared {@link Converter} used by all test cases.
     */
    private static Converter converter;

//     @AfterAll
    static void teardownAfterAll() {
        // No external resources to release; simply null out the reference.
        converter = null;
    }

    /**
     * Helper that creates a mock Converter returning a fixed long value.
     */
//     private static Converter mockConverterReturningLong(long value) {
//         Converter mock = Mockito.mock(Converter.class);
//         // The internal toLong implementation ultimately asks the converter to convert to Long.
//         Mockito.when(mock.convert(Mockito.any(), Mockito.eq(Long.class))).thenReturn(value);
//         return mock;
//     }

    /**
     * Helper that creates a mock Converter that throws a supplied exception.
     */
//     private static Converter mockConverterThrowing(RuntimeException ex) {
//         Converter mock = Mockito.mock(Converter.class);
//         Mockito.when(mock.convert(Mockito.any(), Mockito.eq(Long.class))).thenThrow(ex);
//         return mock;
//     }

    /**
     * Helper that creates a mock Converter that returns an invalid type (String).
     */
//     private static Converter mockConverterReturningInvalid() {
//         Converter mock = Mockito.mock(Converter.class);
//         Mockito.when(mock.convert(Mockito.any(), Mockito.eq(Long.class))).thenThrow(new ClassCastException("Invalid conversion result"));
//         return mock;
//     }

    /**
     * Parameter source for numeric zero / non‑zero cases (primitives, wrappers, strings).
     */
//     private static Stream<Arguments> numericZeroNonZeroProvider() {
//         return // zero primitive int
//         Stream.// zero primitive int
//         of(// positive int
//         arguments(0, false, "Numeric primitive zero should be converted to false"), // negative int
//         arguments(42, true, "Positive integer should be true"), // string "0"
//         arguments(-7, true, "Negative integer should be true"), // string non‑zero
//         arguments("0", false, "String \"0\" should be false"), // null
//         arguments("12345", true, "String \"12345\" should be true"), arguments(null, false, "Null source should be false"));
//     }

    /**
     * Boolean and non‑numeric inputs (including expected exceptions).
     */
//     private static Stream<Arguments> booleanAndNonNumericProvider() {
//         return Stream.of(arguments(true, true, null, "Boolean true should be true"), arguments(false, false, null, "Boolean false should be false"), arguments("", null, NumberFormatException.class, "Empty string should cause NFE"), arguments("not a number", null, NumberFormatException.class, "Non‑numeric string should cause NFE"));
//     }

    /**
     * Edge numeric values (large longs, floating‑point, etc.).
     */
//     private static Stream<Arguments> edgeNumericProvider() {
//         return Stream.of(arguments(Long.MAX_VALUE, true, "Long.MAX_VALUE should be true"), arguments(Long.MIN_VALUE, true, "Long.MIN_VALUE should be true"), arguments(0L, false, "Zero Long object should be false"), arguments(0.0, false, "Floating‑point zero should be false"), arguments(1.5, true, "Non‑zero double should be true"));
//     }

    /**
     * Numeric strings with whitespace and signs.
     */
//     private static Stream<Arguments> whitespaceAndSignProvider() {
//         return Stream.of(arguments("  42 ", true, "String with whitespace should be true"), arguments("+0", false, "Explicit plus zero should be false"), arguments("-0", false, "Explicit minus zero should be false"), arguments("0x10", null, NumberFormatException.class, "Hex string should cause NFE"));
//     }

    /**
     * Unsupported source types – expect IllegalArgumentException.
     */
//     private static Stream<Arguments> unsupportedSourceProvider() {
//         return Stream.of(arguments(new Object(), IllegalArgumentException.class, "Arbitrary Object should cause IAE"), arguments(new java.util.Date(), IllegalArgumentException.class, "Date instance should cause IAE"));
//     }

    /**
     * Special numeric values – NaN and infinities – expect IllegalArgumentException.
     */
//     private static Stream<Arguments> specialNumericProvider() {
//         return Stream.of(arguments(Double.NaN, IllegalArgumentException.class, "NaN should cause IAE"), arguments(Double.POSITIVE_INFINITY, IllegalArgumentException.class, "Positive infinity should cause IAE"), arguments(Float.NEGATIVE_INFINITY, IllegalArgumentException.class, "Negative infinity should cause IAE"));
//     }

    /**
     * Convert the supplied source object to the requested target type.
     *
     * @param source      the object to convert
     * @param targetClass the class we want to convert to
     * @param <T>         the target type
     * @return the converted value
     */
//     <T> T convert(Object source, Class<T> targetClass);

//     @Test
//     void atomicBooleanIsTrueWhenLongIsNonZero() {
//         // GIVEN
//         Long source = 42L;
//         // WHEN
//         AtomicBoolean result = NumberConversions.toAtomicBoolean(source, converter);
//         // THEN
//         assertNotNull(result, "Resulting AtomicBoolean should not be null");
//         assertTrue(result.get(), "AtomicBoolean should be true for non‑zero long");
//     }

//     @Test
//     void atomicBooleanIsFalseWhenLongIsZero() {
//         // GIVEN
//         Long source = 0L;
//         // WHEN
//         AtomicBoolean result = NumberConversions.toAtomicBoolean(source, converter);
//         // THEN
//         assertNotNull(result);
//         assertFalse(result.get(), "AtomicBoolean should be false for zero long");
//     }

//     @Test
//     void atomicBooleanHandlesStringNumbers() {
//         // GIVEN
//         String source = "123";
//         // WHEN
//         AtomicBoolean result = NumberConversions.toAtomicBoolean(source, converter);
//         // THEN
//         assertTrue(result.get(), "String representing a non‑zero number should yield true");
//     }

//     @Test
//     void atomicBooleanHandlesStringZero() {
//         // GIVEN
//         String source = "0";
//         // WHEN
//         AtomicBoolean result = NumberConversions.toAtomicBoolean(source, converter);
//         // THEN
//         assertFalse(result.get(), "String representing zero should yield false");
//     }

//     @Test
//     void atomicBooleanHandlesBooleanTrue() {
//         // GIVEN
//         Boolean source = Boolean.TRUE;
//         // WHEN
//         AtomicBoolean result = NumberConversions.toAtomicBoolean(source, converter);
//         // THEN
//         assertTrue(result.get(), "Boolean true should be converted to true");
//     }

//     @Test
//     void atomicBooleanHandlesBooleanFalse() {
//         // GIVEN
//         Boolean source = Boolean.FALSE;
//         // WHEN
//         AtomicBoolean result = NumberConversions.toAtomicBoolean(source, converter);
//         // THEN
//         assertFalse(result.get(), "Boolean false should be converted to false");
//     }

//     @Test
//     void atomicBooleanHandlesNullSource() {
//         // GIVEN
//         Object source = null;
//         // WHEN
//         AtomicBoolean result = NumberConversions.toAtomicBoolean(source, converter);
//         // THEN
//         // Converter returns 0 for null when converting to a primitive/number,
//         // therefore the AtomicBoolean should be false.
//         assertFalse(result.get(), "Null source should be treated as zero and yield false");
//     }

//     @Test
//     void atomicBooleanHandlesFloatingPointNumber() {
//         // GIVEN
//         // non‑zero double
//         Double source = 0.0001;
//         // WHEN
//         AtomicBoolean result = NumberConversions.toAtomicBoolean(source, converter);
//         // THEN
//         assertTrue(result.get(), "Non‑zero floating‑point number should yield true");
//     }

//     @Test
//     void atomicBooleanHandlesZeroFloatingPointNumber() {
//         // GIVEN
//         Double source = 0.0;
//         // WHEN
//         AtomicBoolean result = NumberConversions.toAtomicBoolean(source, converter);
//         // THEN
//         assertFalse(result.get(), "Zero floating‑point number should yield false");
//     }

//     @ParameterizedTest(name = "{2}")
//     @MethodSource("numericZeroNonZeroProvider")
//     void testNumericZeroAndNonZero(Object from, boolean expectedTrue, String description) {
//         AtomicBoolean result = NumberConversions.toAtomicBoolean(from, converter);
//         assertEquals(expectedTrue, result.get(), description);
//     }

//     @ParameterizedTest(name = "{3}")
//     @MethodSource("booleanAndNonNumericProvider")
//     void testBooleanAndNonNumeric(Object from, Boolean expected, Class<? extends Throwable> expectedException, String description) {
//         if (expectedException != null) {
//             assertThrows(expectedException, () -> NumberConversions.toAtomicBoolean(from, converter), description);
//         } else {
//             AtomicBoolean result = NumberConversions.toAtomicBoolean(from, converter);
//             assertEquals(expected, result.get(), description);
//         }
//     }

//     @ParameterizedTest(name = "{2}")
//     @MethodSource("edgeNumericProvider")
//     void testEdgeNumericValues(Object from, boolean expected, String description) {
//         AtomicBoolean result = NumberConversions.toAtomicBoolean(from, converter);
//         assertEquals(expected, result.get(), description);
//     }

    /**
     * Custom converter overrides – mockZeroConverter and mockOneConverter.
     */
//     @Test
//     void testCustomConverterZeroOverride() {
//         // Mock that always returns 0L regardless of input.
//         Converter mockZero = mockConverterReturningLong(0L);
//         AtomicBoolean result = NumberConversions.toAtomicBoolean(999, mockZero);
//         assertFalse(result.get(), "MockZeroConverter forces false even for non‑zero source");
//     }

//     @Test
//     void testCustomConverterOneOverride() {
//         // Mock that always returns 1L.
//         Converter mockOne = mockConverterReturningLong(1L);
//         AtomicBoolean result = NumberConversions.toAtomicBoolean(-123, mockOne);
//         assertTrue(result.get(), "MockOneConverter forces true regardless of source");
//     }

//     @ParameterizedTest(name = "{2}")
//     @MethodSource("whitespaceAndSignProvider")
//     void testWhitespaceAndSignStrings(Object from, Boolean expected, Class<? extends Throwable> expectedException, String description) {
//         if (expectedException != null) {
//             assertThrows(expectedException, () -> NumberConversions.toAtomicBoolean(from, converter), description);
//         } else {
//             AtomicBoolean result = NumberConversions.toAtomicBoolean(from, converter);
//             assertEquals(expected, result.get(), description);
//         }
//     }

//     @ParameterizedTest(name = "{2}")
//     @MethodSource("unsupportedSourceProvider")
//     void testUnsupportedSources(Object from, Class<? extends Throwable> expectedException, String description) {
//         assertThrows(expectedException, () -> NumberConversions.toAtomicBoolean(from, converter), description);
//     }

//     @ParameterizedTest(name = "{2}")
//     @MethodSource("specialNumericProvider")
//     void testSpecialNumericValues(Object from, Class<? extends Throwable> expectedException, String description) {
//         assertThrows(expectedException, () -> NumberConversions.toAtomicBoolean(from, converter), description);
//     }

    /**
     * Converter that throws a RuntimeException – the exception must propagate.
     */
//     @Test
//     void testConverterThrowsRuntimeException() {
//         Converter exceptionConverter = mockConverterThrowing(new RuntimeException("boom"));
//         RuntimeException ex = assertThrows(RuntimeException.class, () -> NumberConversions.toAtomicBoolean(123, exceptionConverter), "Converter exception should propagate as RuntimeException");
//         assertEquals("boom", ex.getMessage());
//     }

    /**
     * Converter that returns an invalid type – expect ClassCastException.
     */
//     @Test
//     void testConverterReturnsInvalidType() {
//         Converter invalidReturn = mockConverterReturningInvalid();
//         assertThrows(ClassCastException.class, () -> NumberConversions.toAtomicBoolean(123, invalidReturn), "Returning a non‑Number should cause ClassCastException");
//     }

    /**
     * Overflow handling – BigInteger / BigDecimal beyond long range – expect ArithmeticException.
     */
//     @Test
//     void testOverflowBigInteger() {
//         // Simulate a conversion that yields a BigInteger larger than Long.MAX_VALUE.
//         Converter mock = Mockito.mock(Converter.class);
//         // Long.MAX_VALUE + 1
//         java.math.BigInteger tooBig = new java.math.BigInteger("9223372036854775808");
//         Mockito.when(mock.convert(Mockito.any(), Mockito.eq(Long.class))).thenThrow(new ArithmeticException("overflow"));
//         assertThrows(ArithmeticException.class, () -> NumberConversions.toAtomicBoolean(tooBig, mock), "BigInteger overflow should cause ArithmeticException");
//     }

//     @Test
//     void testOverflowBigDecimal() {
//         // Simulate a conversion that yields a BigDecimal with a fractional part.
//         Converter mock = Mockito.mock(Converter.class);
//         java.math.BigDecimal fractional = new java.math.BigDecimal("123.456");
//         Mockito.when(mock.convert(Mockito.any(), Mockito.eq(Long.class))).thenThrow(new ArithmeticException("overflow"));
//         assertThrows(ArithmeticException.class, () -> NumberConversions.toAtomicBoolean(fractional, mock), "BigDecimal with fraction should cause ArithmeticException");
//     }
}