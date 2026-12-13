package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.Year;
import java.util.HashMap;
import java.util.Map;
import static com.cedarsoftware.util.convert.MapConversions.YEAR;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class YearConversions_toShort_Test {

    /**
     * Shared Converter used by all test cases.
     */
    private static Converter converter;

    @BeforeAll
    static void setupBeforeAll() {
        // Use the constructor that accepts ConverterOptions (default options).
//         converter = new Converter(new ConverterOptions());
    }

    @AfterAll
    static void teardownAfterAll() {
        // Release the static reference – not strictly required but keeps the pattern tidy.
        converter = null;
    }

    /**
     * Helper that converts a numeric expected value (as String) to a primitive short.
     */
    private static short parseExpected(String expected) {
        return Short.parseShort(expected);
    }

    private static Stream<Arguments> validConversionProvider() {
        return Stream.of(Arguments.of("Integer within short range should be returned unchanged.", 123, "123"), Arguments.of("Integer exceeding short max (32767) is cast to short, resulting in overflow.", 40000, "-25536"), Arguments.of("Long value within short range converts correctly.", 123L, "123"), Arguments.of("BigInteger larger than Short.MAX_VALUE is cast to short, producing overflow.", new BigInteger("50000"), "-15536"), Arguments.of("Numeric string representing a value inside short range is parsed and returned.", "-200", "-200"), Arguments.of("Numeric string exceeding short range is parsed to int then cast, causing overflow.", "70000", "-25536"), Arguments.of("Year instance is converted to its int value (1999) and then cast to short.", Year.of(1999), "1999"), Arguments.of("Boolean true is interpreted as 1 and cast to short.", true, "1"), Arguments.of("Boolean false is interpreted as 0 and cast to short.", false, "0"));
    }

    private static Stream<Arguments> yearBoundaryProvider() {
        return Stream.of(Arguments.of("Year equal to Short.MAX_VALUE converts without overflow.", Year.of(32767), "32767"), Arguments.of("Year equal to Short.MIN_VALUE converts without overflow.", Year.of(-32768), "-32768"), Arguments.of("Year just above Short.MAX_VALUE overflows to Short.MIN_VALUE after casting.", Year.of(32768), "-32768"), Arguments.of("Year just below Short.MIN_VALUE overflows to Short.MAX_VALUE after casting.", Year.of(-32769), "32767"));
    }

    private static Stream<Arguments> floatingPointProvider() {
        return Stream.of(Arguments.of("Float value is truncated to int before casting to short.", 123.45f, "123"), Arguments.of("Double value is truncated to int before casting to short.", -123.99d, "-123"));
    }

    private static Stream<Arguments> atomicProvider() {
        return Stream.of(Arguments.of("AtomicInteger value is extracted and converted to short.", new AtomicInteger(12345), "12345"), Arguments.of("AtomicLong exceeding short range overflows after casting.", new AtomicLong(40000L), "-25536"), Arguments.of("AtomicBoolean true is interpreted as 1.", new AtomicBoolean(true), "1"), Arguments.of("AtomicBoolean false is interpreted as 0.", new AtomicBoolean(false), "0"));
    }

    private static Stream<Arguments> directShortProvider() {
        return Stream.of(Arguments.of("A primitive short value is returned unchanged.", (short) 200, "200"), Arguments.of("A Short wrapper instance is unboxed and returned unchanged.", Short.valueOf((short) -200), "-200"));
    }

    private static Stream<Arguments> negativeOverflowProvider() {
        return Stream.of(Arguments.of("Integer less than Short.MIN_VALUE overflows to a positive short value.", -40000, "25536"), Arguments.of("BigInteger less than Short.MIN_VALUE overflows to a positive short value.", new BigInteger("-50000"), "15536"));
    }

    private static Stream<Arguments> unsupportedProvider() {
        return Stream.of(Arguments.of("An object of a type that has no defined conversion path should trigger an IllegalArgumentException.", new Object()), Arguments.of("Array types are not supported for numeric conversion and should raise IllegalArgumentException.", new int[] { 1, 2, 3 }), Arguments.of("A Character instance cannot be interpreted as a numeric value and must cause IllegalArgumentException.", 'A'));
    }

    private static Stream<Arguments> floatingSpecialProvider() {
        return Stream.of(Arguments.of("NaN is not a valid integer representation; conversion should fail with IllegalArgumentException.", Float.NaN), Arguments.of("Infinity cannot be converted to an int; the method should throw IllegalArgumentException.", Double.POSITIVE_INFINITY));
    }

    @Test
    void toShort_fromYear_returnsYearValueAsShort() {
        Year year = Year.of(2021);
        short result = YearConversions.toShort(year, converter);
        assertEquals((short) 2021, result, "Year should be converted to its numeric value");
    }

    @Test
    void toShort_fromStringNumber_returnsParsedShort() {
        String source = "12345";
        short result = YearConversions.toShort(source, converter);
        assertEquals((short) 12345, result);
    }

    @Test
    void toShort_fromInteger_returnsCastedShort() {
        // within short range
        Integer source = 30000;
        short result = YearConversions.toShort(source, converter);
        assertEquals((short) 30000, result);
    }

    @Test
    void toShort_fromLong_returnsCastedShort() {
        // exceeds short range – expect truncation as per Java casting rules
        Long source = 40000L;
        short result = YearConversions.toShort(source, converter);
        assertEquals((short) (int) 40000L, result);
    }

    @Test
    void toShort_fromMapWithYearKey_returnsYearValue() {
        Map<String, Object> map = new HashMap<>();
        map.put(YEAR, 1999);
        short result = YearConversions.toShort(map, converter);
        assertEquals((short) 1999, result);
    }

    @Test
    void toShort_fromMapWithValueKey_returnsValue() {
        // When a map does not contain the YEAR key, the generic "value" key is used by Converter.
        Map<String, Object> map = new HashMap<>();
        map.put("value", 2022);
        short result = YearConversions.toShort(map, converter);
        assertEquals((short) 2022, result);
    }

    @Test
    void toShort_fromNull_returnsZero() {
        short result = YearConversions.toShort(null, converter);
        assertEquals((short) 0, result, "Null source should yield 0 for primitive short");
    }

    @Test
    void toShort_fromBooleanTrue_returnsOne() {
        Boolean source = Boolean.TRUE;
        short result = YearConversions.toShort(source, converter);
        assertEquals((short) 1, result);
    }

    @Test
    void toShort_fromBooleanFalse_returnsZero() {
        Boolean source = Boolean.FALSE;
        short result = YearConversions.toShort(source, converter);
        assertEquals((short) 0, result);
    }

    @Test
    void toShort_fromBigDecimal_returnsCastedShort() {
        java.math.BigDecimal source = new java.math.BigDecimal("32760");
        short result = YearConversions.toShort(source, converter);
        assertEquals((short) 32760, result);
    }

    @Test
    void toShort_fromBigInteger_returnsCastedShort() {
        java.math.BigInteger source = new java.math.BigInteger("32761");
        short result = YearConversions.toShort(source, converter);
        assertEquals((short) 32761, result);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("validConversionProvider")
    void toShort_validConversions(String description, Object from, String expectedStr) {
        short expected = parseExpected(expectedStr);
        short actual = YearConversions.toShort(from, converter);
        assertEquals(expected, actual, description);
    }

    @Test
    void toShort_nullInput_returnsZero() {
        short result = YearConversions.toShort(null, converter);
        assertEquals((short) 0, result, "Null input should be treated as zero for numeric conversion.");
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("yearBoundaryProvider")
    void toShort_yearBoundaries(String description, Year year, String expectedStr) {
        short expected = parseExpected(expectedStr);
        short actual = YearConversions.toShort(year, converter);
        assertEquals(expected, actual, description);
    }

    @Test
    void toShort_nonNumericString_throwsNumberFormatException() {
        assertThrows(NumberFormatException.class, () -> YearConversions.toShort("abc", converter), "A non‑numeric string should cause a NumberFormatException.");
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("floatingPointProvider")
    void toShort_floatingPointConversions(String description, Object from, String expectedStr) {
        short expected = parseExpected(expectedStr);
        short actual = YearConversions.toShort(from, converter);
        assertEquals(expected, actual, description);
    }

    @Test
    void toShort_bigDecimalOverflow_returnsCastedShort() {
        BigDecimal src = new BigDecimal("40000");
        // Java casting overflow
        short expected = (short) 40000;
        short actual = YearConversions.toShort(src, converter);
        assertEquals(expected, actual, "BigDecimal larger than Short.MAX_VALUE overflows after casting to short.");
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("atomicProvider")
    void toShort_atomicConversions(String description, Object from, String expectedStr) {
        short expected = parseExpected(expectedStr);
        short actual = YearConversions.toShort(from, converter);
        assertEquals(expected, actual, description);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("directShortProvider")
    void toShort_directShortInputs(String description, Object from, String expectedStr) {
        short expected = parseExpected(expectedStr);
        short actual = YearConversions.toShort(from, converter);
        assertEquals(expected, actual, description);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("negativeOverflowProvider")
    void toShort_negativeOverflow(String description, Object from, String expectedStr) {
        short expected = parseExpected(expectedStr);
        short actual = YearConversions.toShort(from, converter);
        assertEquals(expected, actual, description);
    }

    @Test
    void toShort_nullConverter_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> YearConversions.toShort(123, null), "Passing a null Converter should cause a NullPointerException before any conversion is attempted.");
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("unsupportedProvider")
    void toShort_unsupportedTypes(String description, Object from) {
        assertThrows(IllegalArgumentException.class, () -> YearConversions.toShort(from, converter), description);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("floatingSpecialProvider")
    void toShort_floatingSpecialValues(String description, Object from) {
        assertThrows(IllegalArgumentException.class, () -> YearConversions.toShort(from, converter), description);
    }
}