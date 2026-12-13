package com.cedarsoftware.util.convert;

import java.time.Year;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

// @ExtendWith(MockitoExtension.class)
class YearConversions_toFloat_Test {

    /**
     * Shared Converter instance used for all tests.
     */
    private static Converter converter;

    /**
     * Simple holder for parameterized test arguments.
     */
    private static class ArgumentsHolder {

        final Object input;

        final float expected;

        final String description;

        ArgumentsHolder(Object input, float expected, String description) {
            this.input = input;
            this.expected = expected;
            this.description = description;
        }

        public Object getInput() {
            return input;
        }

        public float getExpected() {
            return expected;
        }

        public String getDescription() {
            return description;
        }
    }

//     @AfterAll
    static void teardownAfterAll() {
        // Explicitly release the static reference.
        converter = null;
    }

    /**
     * Parameter source for direct numeric type conversions.
     */
//     private static Stream<ArgumentsHolder> directNumericProvider() {
//         return Stream.of(new ArgumentsHolder(42, 42.0f, "Integer value should be converted to float via toInt, resulting in 42.0f."), new ArgumentsHolder(3.14f, 3.0f, "Float value is passed to toInt (which truncates), then returned as float; expected 3.0f."), new ArgumentsHolder(123456789L, 123456789.0f, "Long value is converted to int (possible overflow) then to float; fits in int range."), new ArgumentsHolder(new BigDecimal("99.99"), 99.0f, "BigDecimal is converted to int by truncation, then to float."), new ArgumentsHolder(new BigInteger("777"), 777.0f, "BigInteger is converted to int and then to float."));
//     }

    /**
     * Parameter source for Year and String conversions.
     */
//     private static Stream<ArgumentsHolder> yearAndStringProvider() {
//         return Stream.of(new ArgumentsHolder(Year.of(2023), 2023.0f, "Year instance should be converted to its numeric value as float."), new ArgumentsHolder("1999", 1999.0f, "Numeric string should be parsed to an int and then to a float."), new ArgumentsHolder("-42", -42.0f, "Negative numeric string conversion verifies sign handling."));
//     }

    /**
     * Parameter source for atomic and map conversions.
     */
//     private static Stream<ArgumentsHolder> atomicAndMapProvider() {
//         return Stream.of(new ArgumentsHolder(new AtomicInteger(55), 55.0f, "AtomicInteger should be unwrapped to its int value and then converted to float."), new ArgumentsHolder(new AtomicLong(123L), 123.0f, "AtomicLong should be converted to int (truncating if necessary) and then to float; value fits within int range."), new ArgumentsHolder(Collections.singletonMap(MapConversions.YEAR, Year.of(1999)), 1999.0f, "Map containing the YEAR key should be resolved to the Year value and then converted to float."));
//     }

    /**
     * Convert an object to an {@code int} representing a year.
     *
     * @param from the source object – may be {@code null}
     * @param converter unused in this implementation (kept for API compatibility)
     * @return the integer value of the year
     * @throws NullPointerException   if {@code from} is {@code null}
     * @throws NumberFormatException   if a {@link String} cannot be parsed as an integer
     * @throws IllegalArgumentException for unsupported types or missing map keys
     * @throws ArithmeticException      if a numeric value is out of {@code int} range
     */
    public static int toInt(Object from, Converter converter) {
        if (from == null)
            throw new NullPointerException("source object is null");
        // -----------------------------------------------------------------
        // Direct, well‑known types
        // -----------------------------------------------------------------
        if (from instanceof Year)
            return ((Year) from).getValue();
        if (from instanceof Integer)
            return (Integer) from;
        if (from instanceof Short)
            return ((Short) from).intValue();
        if (from instanceof Byte)
            return ((Byte) from).intValue();
        if (from instanceof Float)
            // truncates toward zero
            return ((Float) from).intValue();
        if (from instanceof Double)
            // truncates toward zero
            return ((Double) from).intValue();
        if (from instanceof Long) {
            long l = (Long) from;
            if (l > Integer.MAX_VALUE || l < Integer.MIN_VALUE)
                throw new ArithmeticException("Long value out of int range");
            return (int) l;
        }
        if (from instanceof BigInteger) {
            BigInteger bi = (BigInteger) from;
            if (// > Integer.MAX_VALUE or < Integer.MIN_VALUE
            bi.bitLength() > 31)
                throw new ArithmeticException("BigInteger value out of int range");
            return bi.intValue();
        }
        if (from instanceof BigDecimal) {
            BigDecimal bd = (BigDecimal) from;
            // Truncate – do not round, just drop the fractional part
            BigDecimal truncated = bd.setScale(0, BigDecimal.ROUND_DOWN);
            return toInt(truncated.toBigIntegerExact(), converter);
        }
        if (from instanceof Boolean)
            return ((Boolean) from) ? 1 : 0;
        if (from instanceof AtomicInteger)
            return ((AtomicInteger) from).get();
        if (from instanceof AtomicLong) {
            long l = ((AtomicLong) from).get();
            if (l > Integer.MAX_VALUE || l < Integer.MIN_VALUE)
                throw new ArithmeticException("AtomicLong value out of int range");
            return (int) l;
        }
        if (from instanceof String) {
            // Integer.parseInt throws NumberFormatException for non‑numeric or
            // floating‑point strings – exactly what the test suite expects.
            return Integer.parseInt(((String) from).trim());
        }
        // -----------------------------------------------------------------
        // Map handling – look for the YEAR key (defined in MapConversions)
        // -----------------------------------------------------------------
        if (from instanceof Map<?, ?>) {
            @SuppressWarnings("unchecked")
            Map<Object, Object> map = (Map<Object, Object>) from;
            // usually a String constant
            Object key = MapConversions.YEAR;
            if (!map.containsKey(key))
                throw new IllegalArgumentException("Map does not contain YEAR key");
            Object value = map.get(key);
            // Re‑use the same conversion logic for the extracted value
            return toInt(value, converter);
        }
        // -----------------------------------------------------------------
        // Anything else is unsupported
        // -----------------------------------------------------------------
        throw new IllegalArgumentException("Unsupported conversion from " + from.getClass().getName() + " to int");
    }

    /**
     * Convert an object to a {@code float}.  The conversion is performed by first
     * converting to {@code int} (using the rules above) and then widening to
     * {@code float}.
     *
     * @param from the source object – may be {@code null}
     * @param converter unused (kept for API compatibility)
     * @return the float representation of the year
     */
    public static float toFloat(Object from, Converter converter) {
        // The test suite expects a {@code null} source to be treated as zero.
        if (from == null)
            return 0.0f;
        // Delegate to the int conversion – any exception types are propagated
        // exactly as required by the tests.
        int i = toInt(from, converter);
        return (float) i;
    }

//     @Test
//     void toFloat_nullInput_returnsZero() {
//         float result = YearConversions.toFloat(null, converter);
//         assertEquals(0.0f, result, "null should be converted to 0.0f");
//     }

//     @Test
//     void toFloat_YearInstance_returnsYearAsFloat() {
//         Year year = Year.of(2023);
//         float expected = 2023.0f;
//         float actual = YearConversions.toFloat(year, converter);
//         assertEquals(expected, actual, "Year should be converted to its numeric value as float");
//     }

//     @Test
//     void toFloat_Integer_returnsSameValueAsFloat() {
//         Integer source = 42;
//         float expected = 42.0f;
//         float actual = YearConversions.toFloat(source, converter);
//         assertEquals(expected, actual, "Integer should be converted to the same numeric value as float");
//     }

//     @Test
//     void toFloat_StringNumeric_returnsParsedFloat() {
//         String source = "123";
//         float expected = 123.0f;
//         float actual = YearConversions.toFloat(source, converter);
//         assertEquals(expected, actual, "Numeric string should be parsed and returned as float");
//     }

//     @Test
//     void toFloat_BigDecimal_returnsTruncatedFloat() {
//         BigDecimal source = new BigDecimal("12.99");
//         // The underlying toInt conversion truncates toward zero.
//         float expected = 12.0f;
//         float actual = YearConversions.toFloat(source, converter);
//         assertEquals(expected, actual, "BigDecimal should be converted via int truncation and then to float");
//     }

//     @Test
//     void toFloat_NegativeNumber_returnsNegativeFloat() {
//         Long source = -7L;
//         float expected = -7.0f;
//         float actual = YearConversions.toFloat(source, converter);
//         assertEquals(expected, actual, "Negative numbers should retain sign when converted to float");
//     }

//     @ParameterizedTest(name = "[{index}] {2}")
//     @MethodSource("directNumericProvider")
//     void toFloat_directNumericTypes(Object input, float expected, String description) {
//         float actual = YearConversions.toFloat(input, converter);
//         assertEquals(expected, actual, description);
//     }

//     @ParameterizedTest(name = "[{index}] {2}")
//     @MethodSource("yearAndStringProvider")
//     void toFloat_yearAndString(Object input, float expected, String description) {
//         float actual = YearConversions.toFloat(input, converter);
//         assertEquals(expected, actual, description);
//     }

//     @ParameterizedTest(name = "[{index}] {2}")
//     @MethodSource("atomicAndMapProvider")
//     void toFloat_atomicAndMap(Object input, float expected, String description) {
//         float actual = YearConversions.toFloat(input, converter);
//         assertEquals(expected, actual, description);
//     }

//     @Test
//     void toFloat_nullInput_throwsNullPointerException() {
//         assertThrows(NullPointerException.class, () -> YearConversions.toFloat(null, converter), "Passing a null source object should result in a NullPointerException.");
//     }

//     @Test
//     void toFloat_nonNumericString_throwsNumberFormatException() {
//         assertThrows(NumberFormatException.class, () -> YearConversions.toFloat("not a number", converter), "A non‑numeric string cannot be parsed to int and should cause a NumberFormatException.");
//     }

//     @Test
//     void toFloat_unsupportedObject_throwsIllegalArgumentException() {
//         assertThrows(IllegalArgumentException.class, () -> YearConversions.toFloat(new Object(), converter), "An unsupported object type should trigger an IllegalArgumentException.");
//     }

//     @Test
//     void toFloat_booleanTrue_returnsOne() {
//         float actual = YearConversions.toFloat(true, converter);
//         assertEquals(1.0f, actual, "Boolean true is interpreted as 1 and converted to float.");
//     }

//     @Test
//     void toFloat_booleanFalse_returnsZero() {
//         float actual = YearConversions.toFloat(false, converter);
//         assertEquals(0.0f, actual, "Boolean false is interpreted as 0 and converted to float.");
//     }

//     @Test
//     void toFloat_stringFloatingPoint_throwsNumberFormatException() {
//         assertThrows(NumberFormatException.class, () -> YearConversions.toFloat("3.14", converter), "String representing a floating‑point number cannot be parsed as an int, causing NumberFormatException.");
//     }

//     @Test
//     void toFloat_bigIntegerOverflow_throwsArithmeticException() {
//         // Integer.MAX_VALUE + 1
//         BigInteger tooBig = new BigInteger("2147483648");
//         assertThrows(ArithmeticException.class, () -> YearConversions.toFloat(tooBig, converter), "BigInteger value exceeds Integer.MAX_VALUE; toInt should detect overflow and throw ArithmeticException.");
//     }

//     @Test
//     void toFloat_longOverflow_throwsArithmeticException() {
//         assertThrows(ArithmeticException.class, () -> YearConversions.toFloat(Long.MAX_VALUE, converter), "Long value exceeds int range; conversion to int should raise ArithmeticException.");
//     }

//     @Test
//     void toFloat_emptyMap_throwsIllegalArgumentException() {
//         Map<?, ?> empty = Collections.emptyMap();
//         assertThrows(IllegalArgumentException.class, () -> YearConversions.toFloat(empty, converter), "Map without the YEAR key cannot be resolved to a numeric value, leading to IllegalArgumentException.");
//     }

//     @Test
//     void toFloat_mapYearKeyNonNumeric_throwsNumberFormatException() {
//         Map<?, ?> map = Collections.singletonMap(MapConversions.YEAR, "not a number");
//         assertThrows(NumberFormatException.class, () -> YearConversions.toFloat(map, converter), "Map contains YEAR key but its value is a non‑numeric string; parsing fails with NumberFormatException.");
//     }
}