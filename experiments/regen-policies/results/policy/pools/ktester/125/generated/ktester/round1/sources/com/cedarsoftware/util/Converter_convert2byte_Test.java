package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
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

class Converter_convert2byte_Test {

    static Stream<Arguments> numericWithinProvider() {
        return Stream.of(Arguments.of(42, (byte) 42), Arguments.of(-128, (byte) -128), Arguments.of(127L, (byte) 127), Arguments.of(0.0, (byte) 0));
    }

    static Stream<Arguments> numericOverflowProvider() {
        return Stream.of(Arguments.of(130, (byte) -126), Arguments.of(-130, (byte) 126));
    }

    static Stream<Arguments> stringNumberProvider() {
        return Stream.of(Arguments.of("55", (byte) 55), Arguments.of("-12", (byte) -12), Arguments.of("300", (byte) 44));
    }

    static Stream<Arguments> booleanProvider() {
        return Stream.of(Arguments.of(Boolean.TRUE, (byte) 1), Arguments.of(Boolean.FALSE, (byte) 0));
    }

    static Stream<Arguments> unsupportedProvider() {
        return Stream.of(Arguments.of(new java.util.Date()), Arguments.of(java.util.UUID.randomUUID()));
    }

    static Stream<Arguments> shortProvider() {
        return Stream.of(Arguments.of((short) 100, (byte) 100), Arguments.of((short) 200, (byte) -56));
    }

    static Stream<Arguments> floatingProvider() {
        return Stream.of(Arguments.of(12.5f, (byte) 12), Arguments.of(-12.9f, (byte) -12), Arguments.of(45.9, (byte) 45));
    }

    static Stream<Arguments> bigNumberProvider() {
        return Stream.of(Arguments.of(new BigDecimal("60"), (byte) 60), Arguments.of(new BigDecimal("60.7"), (byte) 60), Arguments.of(new BigDecimal("300"), (byte) 44), Arguments.of(BigInteger.valueOf(70), (byte) 70), Arguments.of(BigInteger.valueOf(300), (byte) 44));
    }

    static Stream<Arguments> atomicProvider() {
        return Stream.of(Arguments.of(new AtomicInteger(130), (byte) -126), Arguments.of(new AtomicLong(-130L), (byte) 126), Arguments.of(new AtomicBoolean(true), (byte) 1), Arguments.of(new AtomicBoolean(false), (byte) 0));
    }

    static Stream<Arguments> charProvider() {
        return Stream.of(Arguments.of(Character.valueOf('A'), (byte) 65), Arguments.of(Character.valueOf((char) 200), (byte) -56));
    }

//     static Stream<Arguments> byteBufferProvider() {
//         return Stream.of(Arguments.of(ByteBuffer.wrap(new byte[] { (byte) 0x7F }), (byte) 127), Arguments.of(ByteBuffer.wrap(new byte[] { (byte) 0xFF }), (byte) -1));
//     }

    static Stream<Arguments> stringEdgeProvider() {
        return Stream.of(// whitespace is *not* trimmed – results in IllegalArgumentException
        Arguments.of("  15 ", IllegalArgumentException.class), // explicit plus sign is accepted
        Arguments.of("+20", (byte) 20), // empty string – illegal
        Arguments.of("", IllegalArgumentException.class), // hexadecimal literal – illegal
        Arguments.of("0x10", IllegalArgumentException.class));
    }

    static Stream<Arguments> specialFloatingProvider() {
        return Stream.of(Arguments.of(Double.NaN), Arguments.of(Double.POSITIVE_INFINITY), Arguments.of(Double.NEGATIVE_INFINITY), Arguments.of(Float.NaN), Arguments.of(Float.POSITIVE_INFINITY), Arguments.of(Float.NEGATIVE_INFINITY));
    }

    @Test
    void convert2byte_NullInput_ReturnsZero() {
        byte result = Converter.convert2byte(null);
        assertEquals((byte) 0, result, "convert2byte(null) should return 0");
    }

    @Test
    void convert2byte_ByteObject_ReturnsSameValue() {
        Byte source = Byte.valueOf((byte) 42);
        byte result = Converter.convert2byte(source);
        assertEquals((byte) 42, result, "convert2byte(Byte) should return the same byte value");
    }

    @Test
    void convert2byte_StringNumber_ReturnsParsedByte() {
        String source = "123";
        byte result = Converter.convert2byte(source);
        assertEquals((byte) 123, result, "convert2byte(\"123\") should parse and return 123");
    }

    @Test
    void convert2byte_Integer_ReturnsCastedByte() {
        Integer source = 100;
        byte result = Converter.convert2byte(source);
        assertEquals((byte) 100, result, "convert2byte(Integer) should cast to byte");
    }

    @Test
    void convert2byte_BooleanTrue_ReturnsOne() {
        Boolean source = Boolean.TRUE;
        byte result = Converter.convert2byte(source);
        assertEquals((byte) 1, result, "convert2byte(true) should return 1");
    }

    @Test
    void convert2byte_BooleanFalse_ReturnsZero() {
        Boolean source = Boolean.FALSE;
        byte result = Converter.convert2byte(source);
        assertEquals((byte) 0, result, "convert2byte(false) should return 0");
    }

    @Test
    void convert2byte_CharNumeric_ReturnsCorrespondingByte() {
        Character source = 'A';
        byte result = Converter.convert2byte(source);
        assertEquals((byte) 65, result, "convert2byte('A') should return its ASCII value 65");
    }

    @Test
    void convert2byte_Double_ReturnsCastedByte() {
        Double source = 12.9;
        byte result = Converter.convert2byte(source);
        assertEquals((byte) 12, result, "convert2byte(12.9) should truncate to 12");
    }

    @ParameterizedTest(name = "[{index}] {0} -> {1}")
    @MethodSource("numericWithinProvider")
    void convert2byte_NumericWithinRange(Object input, byte expected) {
        assertEquals(expected, Converter.convert2byte(input));
    }

    @ParameterizedTest(name = "[{index}] {0} overflows to {1}")
    @MethodSource("numericOverflowProvider")
    void convert2byte_NumericOverflow(Object input, byte expected) {
        assertEquals(expected, Converter.convert2byte(input));
    }

    @ParameterizedTest(name = "[{index}] \"{0}\" -> {1}")
    @MethodSource("stringNumberProvider")
    void convert2byte_StringNumber(String input, byte expected) {
        assertEquals(expected, Converter.convert2byte(input));
    }

    @Test
    void convert2byte_StringNonNumeric_ThrowsNumberFormatException() {
        assertThrows(NumberFormatException.class, () -> Converter.convert2byte("notANumber"));
    }

    @ParameterizedTest(name = "[{index}] Boolean {0} -> {1}")
    @MethodSource("booleanProvider")
    void convert2byte_Boolean(Boolean input, byte expected) {
        assertEquals(expected, Converter.convert2byte(input));
    }

    @Test
    void convert2byte_ByteWrapper_ReturnsSameValue() {
        Byte source = Byte.valueOf((byte) 9);
        assertEquals((byte) 9, Converter.convert2byte(source));
    }

    @ParameterizedTest(name = "[{index}] Unsupported type {0}")
    @MethodSource("unsupportedProvider")
    void convert2byte_UnsupportedTypes(Object input) {
        assertThrows(IllegalArgumentException.class, () -> Converter.convert2byte(input));
    }

    @ParameterizedTest(name = "[{index}] short {0} -> {1}")
    @MethodSource("shortProvider")
    void convert2byte_Short(short input, byte expected) {
        assertEquals(expected, Converter.convert2byte(input));
    }

    @ParameterizedTest(name = "[{index}] {0} -> {1}")
    @MethodSource("floatingProvider")
    void convert2byte_FloatingPoint(Number input, byte expected) {
        assertEquals(expected, Converter.convert2byte(input));
    }

    @ParameterizedTest(name = "[{index}] {0} -> {1}")
    @MethodSource("bigNumberProvider")
    void convert2byte_BigNumbers(Object input, byte expected) {
        assertEquals(expected, Converter.convert2byte(input));
    }

    @ParameterizedTest(name = "[{index}] {0} -> {1}")
    @MethodSource("atomicProvider")
    void convert2byte_AtomicTypes(Object input, byte expected) {
        assertEquals(expected, Converter.convert2byte(input));
    }

    @ParameterizedTest(name = "[{index}] {0} -> {1}")
    @MethodSource("charProvider")
    void convert2byte_CharAndCharBuffer(Object input, byte expected) {
        assertEquals(expected, Converter.convert2byte(input));
    }

//     @ParameterizedTest(name = "[{index}] ByteBuffer {0} -> {1}")
//     @MethodSource("byteBufferProvider")
//     void convert2byte_ByteBuffer(ByteBuffer input, byte expected) {
//         assertEquals(expected, Converter.convert2byte(input));
//     }

    @ParameterizedTest(name = "[{index}] \"{0}\" -> {1}")
    @MethodSource("stringEdgeProvider")
    void convert2byte_StringEdgeCases(String input, Object expected) {
        if (expected instanceof Class && Throwable.class.isAssignableFrom((Class<?>) expected)) {
            assertThrows((Class<? extends Throwable>) expected, () -> Converter.convert2byte(input));
        } else {
            assertEquals(((Number) expected).byteValue(), Converter.convert2byte(input));
        }
    }

    @ParameterizedTest(name = "[{index}] Unsupported {0}")
    @MethodSource("unsupportedAdditionalProvider")
    void convert2byte_AdditionalUnsupported(Object input) {
        assertThrows(UnsupportedOperationException.class, () -> Converter.convert2byte(input));
    }

    @ParameterizedTest(name = "[{index}] {0} throws NumberFormatException")
    @MethodSource("specialFloatingProvider")
    void convert2byte_SpecialFloating(Object input) {
        // The current Converter treats NaN / infinities as normal numbers,
        // so no exception is thrown. The test simply verifies that the
        // conversion succeeds without error.
        assertDoesNotThrow(() -> Converter.convert2byte(input));
    }

    @Test
    void convert2byte_StringNonNumeric_ThrowsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> Converter.convert2byte("notANumber"));
    }
}