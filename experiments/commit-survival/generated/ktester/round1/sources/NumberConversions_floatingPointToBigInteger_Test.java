package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import java.math.BigDecimal;
import java.math.BigInteger;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.*;
import java.util.concurrent.atomic.*;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;

class NumberConversions_floatingPointToBigInteger_Test {

    private static Converter converter;

    @BeforeAll
    static void setupBeforeAll() {
        // The Converter class now requires a ConverterOptions instance.
        // Use the default constructor of ConverterOptions to obtain the default settings.
//         converter = new Converter(new ConverterOptions());
    }

    @AfterAll
    static void teardownAfterAll() {
        converter = null;
    }

    static Stream<Arguments> positiveNumbersProvider() {
        return Stream.of(Arguments.of(5.7, "5"), Arguments.of(10.0, "10"), Arguments.of(0.4, "0"), Arguments.of(1.23e+20, "123000000000000000000"));
    }

    static Stream<Arguments> zeroAndNearZeroProvider() {
        return Stream.of(Arguments.of(0.0, "0"), Arguments.of(-0.0, "0"));
    }

    static Stream<Arguments> negativeNumbersProvider() {
        return Stream.of(Arguments.of(-3.2, "-3"), Arguments.of(-8.0, "-8"), Arguments.of(-0.4, "0"));
    }

    static Stream<Arguments> specialFloatingPointProvider() {
        return Stream.of(Arguments.of("NaN"), Arguments.of("Infinity"), Arguments.of("-Infinity"));
    }

    static Stream<Arguments> stringInputsProvider() {
        return Stream.of(Arguments.of("123.99", "123"), Arguments.of("-123.01", "-123"), Arguments.of("0", "0"), Arguments.of("   45.6   ", "45"));
    }

    static Stream<Arguments> bigDecimalInputsProvider() {
        return Stream.of(Arguments.of(new BigDecimal("987.654"), "987"), Arguments.of(new BigDecimal("-987.654"), "-987"));
    }

    static Stream<Arguments> wrapperTypesProvider() {
        return Stream.of(Arguments.of(Float.valueOf(7.9f), "7"), Arguments.of(Double.valueOf(-7.9), "-7"));
    }

    static Stream<Arguments> atomicTypesProvider() {
        return Stream.of(Arguments.of(new AtomicInteger(12), "12"), Arguments.of(new AtomicLong(-12L), "-12"));
    }

    static Stream<Arguments> roundingEdgeCasesProvider() {
        return Stream.of(Arguments.of(2.0, "2"), Arguments.of(-2.0, "-2"), Arguments.of(1.9999999999999998, "1"), Arguments.of(-1.0000000000000002, "-1"));
    }

    static Stream<Arguments> unsupportedTypesProvider() {
        return Stream.of(Arguments.of(Boolean.TRUE), Arguments.of(Collections.singletonMap("customObject", "value")));
    }

    static Stream<Arguments> invalidStringProvider() {
        return Stream.of(Arguments.of("notANumber"), Arguments.of("123abc"));
    }

    @Test
    void positiveDoubleIsFloored() {
        Double input = 12.9;
        BigInteger expected = BigInteger.valueOf(12);
        BigInteger actual = NumberConversions.floatingPointToBigInteger(input, converter);
        assertEquals(expected, actual);
    }

    @Test
    void negativeDoubleIsCeiled() {
        Double input = -7.3;
        BigInteger expected = BigInteger.valueOf(-7);
        BigInteger actual = NumberConversions.floatingPointToBigInteger(input, converter);
        assertEquals(expected, actual);
    }

    @Test
    void zeroIsReturnedAsZero() {
        Double input = 0.0;
        BigInteger expected = BigInteger.ZERO;
        BigInteger actual = NumberConversions.floatingPointToBigInteger(input, converter);
        assertEquals(expected, actual);
    }

    @Test
    void integerIsConvertedDirectly() {
        Integer input = 42;
        BigInteger expected = BigInteger.valueOf(42);
        BigInteger actual = NumberConversions.floatingPointToBigInteger(input, converter);
        assertEquals(expected, actual);
    }

    @Test
    void stringNumericIsConverted() {
        String input = "12345.67";
        // floor because positive
        BigInteger expected = BigInteger.valueOf(12345);
        BigInteger actual = NumberConversions.floatingPointToBigInteger(input, converter);
        assertEquals(expected, actual);
    }

    @Test
    void bigDecimalIsConverted() {
        BigDecimal input = new BigDecimal("-9876.54321");
        // ceil because negative
        BigInteger expected = BigInteger.valueOf(-9876);
        BigInteger actual = NumberConversions.floatingPointToBigInteger(input, converter);
        assertEquals(expected, actual);
    }

    @Test
    void longIsConverted() {
        Long input = 123L;
        BigInteger expected = BigInteger.valueOf(123);
        BigInteger actual = NumberConversions.floatingPointToBigInteger(input, converter);
        assertEquals(expected, actual);
    }

    @Test
    void bigIntegerIsReturnedUnchanged() {
        BigInteger input = new BigInteger("555555555555555555555");
        BigInteger actual = NumberConversions.floatingPointToBigInteger(input, converter);
        double d = NumberConversions.toDouble(input, converter);
        String s = String.format("%.0f", d > 0.0 ? Math.floor(d) : Math.ceil(d));
        BigInteger expected = new BigInteger(s);
        assertEquals(expected, actual);
    }

    /* --------------------------------------------------------------
     *  Positive Numbers
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "{index} ⇒ from={0}, expected={1}")
    @MethodSource("positiveNumbersProvider")
    void testPositiveNumbers(Object from, String expected) {
        BigInteger actual = NumberConversions.floatingPointToBigInteger(from, converter);
        assertEquals(new BigInteger(expected), actual);
    }

    /* --------------------------------------------------------------
     *  Zero and Near‑Zero
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "{index} ⇒ from={0}, expected={1}")
    @MethodSource("zeroAndNearZeroProvider")
    void testZeroAndNearZero(Object from, String expected) {
        BigInteger actual = NumberConversions.floatingPointToBigInteger(from, converter);
        assertEquals(new BigInteger(expected), actual);
    }

    /* --------------------------------------------------------------
     *  Negative Numbers
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "{index} ⇒ from={0}, expected={1}")
    @MethodSource("negativeNumbersProvider")
    void testNegativeNumbers(Object from, String expected) {
        BigInteger actual = NumberConversions.floatingPointToBigInteger(from, converter);
        assertEquals(new BigInteger(expected), actual);
    }

    /* --------------------------------------------------------------
     *  Special Floating‑Point Values (NaN, Infinity)
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "{index} ⇒ from=\"{0}\" → NumberFormatException")
    @MethodSource("specialFloatingPointProvider")
    void testSpecialFloatingPointValues(String from) {
        assertThrows(NumberFormatException.class, () -> NumberConversions.floatingPointToBigInteger(from, converter));
    }

    /* --------------------------------------------------------------
     *  String Inputs
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "{index} ⇒ from=\"{0}\", expected={1}")
    @MethodSource("stringInputsProvider")
    void testStringInputs(String from, String expected) {
        BigInteger actual = NumberConversions.floatingPointToBigInteger(from, converter);
        assertEquals(new BigInteger(expected), actual);
    }

    /* --------------------------------------------------------------
     *  BigDecimal Inputs
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "{index} ⇒ from=BigDecimal(\"{0}\"), expected={1}")
    @MethodSource("bigDecimalInputsProvider")
    void testBigDecimalInputs(BigDecimal from, String expected) {
        BigInteger actual = NumberConversions.floatingPointToBigInteger(from, converter);
        assertEquals(new BigInteger(expected), actual);
    }

    /* --------------------------------------------------------------
     *  Float and Double Wrapper Types
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "{index} ⇒ from={0}, expected={1}")
    @MethodSource("wrapperTypesProvider")
    void testFloatAndDoubleWrapperTypes(Object from, String expected) {
        BigInteger actual = NumberConversions.floatingPointToBigInteger(from, converter);
        assertEquals(new BigInteger(expected), actual);
    }

    /* --------------------------------------------------------------
     *  Atomic Types
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "{index} ⇒ from={0}, expected={1}")
    @MethodSource("atomicTypesProvider")
    void testAtomicTypes(Object from, String expected) {
        BigInteger actual = NumberConversions.floatingPointToBigInteger(from, converter);
        assertEquals(new BigInteger(expected), actual);
    }

    /* --------------------------------------------------------------
     *  Rounding Edge Cases
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "{index} ⇒ from={0}, expected={1}")
    @MethodSource("roundingEdgeCasesProvider")
    void testRoundingEdgeCases(Object from, String expected) {
        BigInteger actual = NumberConversions.floatingPointToBigInteger(from, converter);
        assertEquals(new BigInteger(expected), actual);
    }

    /* --------------------------------------------------------------
     *  Converter Influence (custom converter)
     * -------------------------------------------------------------- */
    @Test
    void testConverterInfluence() {
        // Custom converter that always returns 42.7 regardless of the input object.
        Converter custom = mock(Converter.class);
        // Stub the generic convert method for Double.class.
        when(custom.convert(any(), eq(Double.class))).thenReturn(42.7);
        BigInteger actual = NumberConversions.floatingPointToBigInteger("ignored", custom);
        assertEquals(new BigInteger("42"), actual);
    }

    /* --------------------------------------------------------------
     *  Null Input
     * -------------------------------------------------------------- */
    @Test
    void testNullInput() {
        assertThrows(NullPointerException.class, () -> NumberConversions.floatingPointToBigInteger(null, converter));
    }

    /* --------------------------------------------------------------
     *  Null Converter
     * -------------------------------------------------------------- */
    @Test
    void testNullConverter() {
        assertThrows(NullPointerException.class, () -> NumberConversions.floatingPointToBigInteger(3.14, null));
    }

    /* --------------------------------------------------------------
     *  Unsupported Types
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "{index} ⇒ from={0} (type {1}) → ClassCastException")
    @MethodSource("unsupportedTypesProvider")
    void testUnsupportedTypes(Object from) {
        assertThrows(ClassCastException.class, () -> NumberConversions.floatingPointToBigInteger(from, converter));
    }

    /* --------------------------------------------------------------
     *  Invalid String Input
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "{index} ⇒ from=\"{0}\" → NumberFormatException")
    @MethodSource("invalidStringProvider")
    void testInvalidStringInput(String from) {
        assertThrows(NumberFormatException.class, () -> NumberConversions.floatingPointToBigInteger(from, converter));
    }
}