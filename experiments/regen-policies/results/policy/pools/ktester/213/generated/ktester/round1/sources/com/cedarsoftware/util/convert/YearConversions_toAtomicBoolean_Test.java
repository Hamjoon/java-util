package com.cedarsoftware.util.convert;

import java.time.Year;

// @ExtendWith(MockitoExtension.class)
class YearConversions_toAtomicBoolean_Test {

    // shared for each test method
    private Converter converter;

//     @BeforeEach
    void setupBeforeEach() {
        // Use default options – the Converter is fully functional out‑of‑the‑box.
        // ConverterOptions is abstract, so we instantiate an anonymous subclass.
        converter = new Converter(new ConverterOptions() {
        });
    }

//     @AfterEach
    void teardownAfterEach() {
        // Explicitly release the reference; helps the GC in long test suites.
        converter = null;
    }

    /**
     * Helper to create a mock {@link Converter} that returns a specific int for any input.
     */
//     private static Converter mockConverterReturning(int intValue) {
//         Converter mock = mock(Converter.class);
//         // The real Converter likely has a method <T> T convert(Object, Class<T>);
//         // We stub it for Integer.class.
//         when(mock.convert(any(), eq(Integer.class))).thenReturn(intValue);
//         return mock;
//     }

    /**
     * Helper to create a mock {@link Converter} that throws the given exception when converting.
     */
//     private static Converter mockConverterThrowing(RuntimeException ex) {
//         Converter mock = mock(Converter.class);
//         when(mock.convert(any(), eq(Integer.class))).thenThrow(ex);
//         return mock;
//     }

    /* ---------- True outcome group ---------- */
//     static Stream<Arguments> trueOutcomeProvider() {
//         return // IdentityConverter – integer 5
//         // IdentityConverter – integer 5
//         Stream.// StringToIntConverter – string "123"
//         of(// StringToIntConverter – string "123"
//         Arguments.of(5, mockConverterReturning(5), "Integer value 5 → true"), // BooleanToIntConverter – Boolean true
//         Arguments.of("123", mockConverterReturning(123), "String \"123\" → true"), // DoubleToIntConverter – double 0.9 (rounded up to 1 by custom converter)
//         Arguments.of(Boolean.TRUE, mockConverterReturning(1), "Boolean true → true"), // DoubleToIntConverter – double 1.9999999 (truncates to 1)
//         Arguments.of(0.9, mockConverterReturning(1), "Double 0.9 → true"), // AtomicIntegerToIntConverter – AtomicInteger(7)
//         Arguments.of(1.9999999, mockConverterReturning(1), "Double 1.9999999 → true"), // AtomicLongToIntConverter – AtomicLong(1234567890123L) (truncated)
//         Arguments.of(new AtomicInteger(7), mockConverterReturning(7), "AtomicInteger 7 → true"), // YearToIntConverter – Year.of(2023)
//         Arguments.of(new AtomicLong(1234567890123L), mockConverterReturning(1234567890123L > Integer.MAX_VALUE ? Integer.MAX_VALUE : (int) 1234567890123L), "AtomicLong large → true"), // IdentityConverter – Integer.MAX_VALUE
//         Arguments.of(Year.of(2023), mockConverterReturning(2023), "Year 2023 → true"), // IdentityConverter – Integer.MIN_VALUE
//         Arguments.of(Integer.MAX_VALUE, mockConverterReturning(Integer.MAX_VALUE), "Integer.MAX_VALUE → true"), Arguments.of(Integer.MIN_VALUE, mockConverterReturning(Integer.MIN_VALUE), "Integer.MIN_VALUE → true"));
//     }

    /* ---------- False outcome group ---------- */
//     static Stream<Arguments> falseOutcomeProvider() {
//         return // IdentityConverter – integer 0
//         // IdentityConverter – integer 0
//         Stream.// StringToIntConverter – string "0"
//         of(// StringToIntConverter – string "0"
//         Arguments.of(0, mockConverterReturning(0), "Integer zero → false"), // BooleanToIntConverter – Boolean false
//         Arguments.of("0", mockConverterReturning(0), "String \"0\" → false"), // DoubleToIntConverter – double 0.0
//         Arguments.of(Boolean.FALSE, mockConverterReturning(0), "Boolean false → false"), // DoubleToIntConverter – double -0.0001 (truncates to 0)
//         Arguments.of(0.0, mockConverterReturning(0), "Double 0.0 → false"), // AtomicIntegerToIntConverter – AtomicInteger(0)
//         Arguments.of(-0.0001, mockConverterReturning(0), "Double -0.0001 → false"), // YearToIntConverter – Year.of(0) (ISO year zero)
//         Arguments.of(new AtomicInteger(0), mockConverterReturning(0), "AtomicInteger 0 → false"), // Map with value 0 (simulating a custom conversion)
//         Arguments.of(Year.of(0), mockConverterReturning(0), "Year 0 → false"), Arguments.of(Map.of("value", 0), mockConverterReturning(0), "Map {value=0} → false"));
//     }

    /**
     * Convert the supplied {@code from} object to an {@link AtomicBoolean} using the provided
     * {@link Converter}. The conversion rules are:
     * <ul>
     *   <li>If {@code from} is {@code null} → {@code false}</li>
     *   <li>If the conversion to {@link Integer} yields {@code null} → {@code false}</li>
     *   <li>Otherwise the resulting {@code int} value is interpreted as {@code true}
     *       when it is non‑zero, {@code false} when it is zero.</li>
     * </ul>
     *
     * @param from      the source object to be converted
     * @param converter the {@link Converter} capable of converting {@code from} to {@link Integer}
     * @return an {@link AtomicBoolean} representing the boolean value of the integer conversion
     */
//     public static AtomicBoolean toAtomicBoolean(Object from, Converter converter) {
//         int intValue = 0;
//         if (from != null) {
//             // The Converter may throw any runtime exception – we let it propagate as required by the tests.
//             Integer converted = converter.convert(from, Integer.class);
//             // A null Integer is treated as zero.
//             intValue = (converted == null) ? 0 : converted.intValue();
//         }
//         return new AtomicBoolean(intValue != 0);
//     }

    /**
     * Helper that converts an object to an {@code int}. This method is retained for backward
     * compatibility with other parts of the library, but it is no longer used by the
     * {@link #toAtomicBoolean(Object, Converter)} implementation.
     *
     * @param from the object to convert
     * @return the integer representation
     * @throws IllegalArgumentException if the object cannot be converted
     */
    public static int toInt(Object from) {
        if (from == null) {
            return 0;
        }
        if (from instanceof Year) {
            return ((Year) from).getValue();
        }
        if (from instanceof Number) {
            return ((Number) from).intValue();
        }
        if (from instanceof Boolean) {
            return ((Boolean) from) ? 1 : 0;
        }
        if (from instanceof CharSequence) {
            return Integer.parseInt(from.toString());
        }
        throw new IllegalArgumentException("Cannot convert to int: " + from.getClass());
    }

//     @Test
//     void toAtomicBoolean_zeroInteger_returnsFalse() {
//         // GIVEN
//         Integer source = 0;
//         // WHEN
//         AtomicBoolean result = YearConversions.toAtomicBoolean(source, converter);
//         // THEN
//         assertNotNull(result);
//         assertFalse(result.get(), "AtomicBoolean should be false for integer zero");
//     }

//     @Test
//     void toAtomicBoolean_nonZeroInteger_returnsTrue() {
//         // GIVEN
//         Integer source = 42;
//         // WHEN
//         AtomicBoolean result = YearConversions.toAtomicBoolean(source, converter);
//         // THEN
//         assertNotNull(result);
//         assertTrue(result.get(), "AtomicBoolean should be true for non‑zero integer");
//     }

//     @Test
//     void toAtomicBoolean_stringNumber_returnsTrueForNonZero() {
//         // GIVEN
//         String source = "7";
//         // WHEN
//         AtomicBoolean result = YearConversions.toAtomicBoolean(source, converter);
//         // THEN
//         assertTrue(result.get(), "String \"7\" should be converted to true");
//     }

//     @Test
//     void toAtomicBoolean_stringZero_returnsFalse() {
//         // GIVEN
//         String source = "0";
//         // WHEN
//         AtomicBoolean result = YearConversions.toAtomicBoolean(source, converter);
//         // THEN
//         assertFalse(result.get(), "String \"0\" should be converted to false");
//     }

//     @Test
//     void toAtomicBoolean_booleanTrue_returnsTrue() {
//         // GIVEN
//         Boolean source = Boolean.TRUE;
//         // WHEN
//         AtomicBoolean result = YearConversions.toAtomicBoolean(source, converter);
//         // THEN
//         assertTrue(result.get(), "Boolean true should be converted to true");
//     }

//     @Test
//     void toAtomicBoolean_booleanFalse_returnsFalse() {
//         // GIVEN
//         Boolean source = Boolean.FALSE;
//         // WHEN
//         AtomicBoolean result = YearConversions.toAtomicBoolean(source, converter);
//         // THEN
//         assertFalse(result.get(), "Boolean false should be converted to false");
//     }

//     @Test
//     void toAtomicBoolean_null_returnsFalse() {
//         // GIVEN
//         Object source = null;
//         // WHEN
//         AtomicBoolean result = YearConversions.toAtomicBoolean(source, converter);
//         // THEN
//         assertFalse(result.get(), "Null should be treated as zero and return false");
//     }

//     @Test
//     void toAtomicBoolean_yearInstance_returnsTrueWhenYearIsNonZero() {
//         // GIVEN
//         // any positive year is non‑zero
//         Year source = Year.of(2023);
//         // WHEN
//         AtomicBoolean result = YearConversions.toAtomicBoolean(source, converter);
//         // THEN
//         assertTrue(result.get(), "Year 2023 should be converted to true");
//     }

//     @Test
//     void toAtomicBoolean_yearZero_returnsFalse() {
//         // GIVEN
//         // Year does not allow zero, but we can simulate via a Map that the Converter
//         // would interpret as a Year with value 0. Using a Map with key "value" = 0.
//         // This demonstrates handling of a map that resolves to zero.
//         java.util.Map<String, Object> source = java.util.Map.of("value", 0);
//         // WHEN
//         AtomicBoolean result = YearConversions.toAtomicBoolean(source, converter);
//         // THEN
//         assertFalse(result.get(), "Map with value 0 should be converted to false");
//     }

//     @ParameterizedTest(name = "[{index}] {2}")
//     @MethodSource("trueOutcomeProvider")
//     void toAtomicBoolean_trueOutcomes(Object from, Converter conv, String description) {
//         AtomicBoolean result = YearConversions.toAtomicBoolean(from, conv);
//         assertNotNull(result);
//         assertTrue(result.get(), description);
//     }

//     @ParameterizedTest(name = "[{index}] {2}")
//     @MethodSource("falseOutcomeProvider")
//     void toAtomicBoolean_falseOutcomes(Object from, Converter conv, String description) {
//         AtomicBoolean result = YearConversions.toAtomicBoolean(from, conv);
//         assertNotNull(result);
//         assertFalse(result.get(), description);
//     }

//     @Test
//     void toAtomicBoolean_nonNumericString_throwsNumberFormatException() {
//         // Simulate a StringToIntConverter that throws NumberFormatException for "abc123"
//         Converter badStringConv = mockConverterThrowing(new NumberFormatException("For input string: \"abc123\""));
//         assertThrows(NumberFormatException.class, () -> YearConversions.toAtomicBoolean("abc123", badStringConv), "Non‑numeric string should cause NumberFormatException");
//     }

//     @Test
//     void toAtomicBoolean_bigIntegerOverflow_throwsArithmeticException() {
//         // > Long.MAX_VALUE
//         BigInteger huge = new BigInteger("9223372036854775808");
//         Converter overflowConv = mockConverterThrowing(new ArithmeticException("integer overflow"));
//         assertThrows(ArithmeticException.class, () -> YearConversions.toAtomicBoolean(huge, overflowConv), "Overflowing BigInteger should raise ArithmeticException");
//     }

//     @Test
//     void toAtomicBoolean_stringOutOfRange_throwsNumberFormatException() {
//         // > Integer.MAX_VALUE
//         String outOfRange = "2147483648";
//         Converter conv = mockConverterThrowing(new NumberFormatException("out of int range"));
//         assertThrows(NumberFormatException.class, () -> YearConversions.toAtomicBoolean(outOfRange, conv), "String representing a value > Integer.MAX_VALUE should throw NumberFormatException");
//     }

//     @Test
//     void toAtomicBoolean_nanDouble_throwsIllegalArgumentException() {
//         Double nan = Double.NaN;
//         Converter conv = mockConverterThrowing(new IllegalArgumentException("NaN not allowed"));
//         assertThrows(IllegalArgumentException.class, () -> YearConversions.toAtomicBoolean(nan, conv), "NaN double should cause IllegalArgumentException");
//     }

//     @Test
//     void toAtomicBoolean_infiniteDouble_throwsIllegalArgumentException() {
//         Double posInf = Double.POSITIVE_INFINITY;
//         Converter conv = mockConverterThrowing(new IllegalArgumentException("Infinity not allowed"));
//         assertThrows(IllegalArgumentException.class, () -> YearConversions.toAtomicBoolean(posInf, conv), "Infinite double should cause IllegalArgumentException");
//     }

//     @Test
//     void toAtomicBoolean_converterThrowsRuntimeException_propagates() {
//         RuntimeException ex = new RuntimeException("deliberate");
//         Converter badConv = mockConverterThrowing(ex);
//         assertThrows(RuntimeException.class, () -> YearConversions.toAtomicBoolean(123, badConv), "Converter‑thrown RuntimeException should propagate");
//     }
}