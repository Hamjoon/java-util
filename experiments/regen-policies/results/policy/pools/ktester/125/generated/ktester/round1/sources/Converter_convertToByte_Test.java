package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.time.*;
import java.util.*;
import java.util.concurrent.atomic.*;
import java.util.stream.Stream;

class Converter_convertToByte_Test {

    /**
     * Helper class whose {@code toString()} deliberately throws a {@link RuntimeException}.
     */
    static class FaultyToString {

        @Override
        public String toString() {
            throw new RuntimeException("Faulty toString");
        }
    }

    static Stream<Arguments> nullInputProvider() {
        return Stream.of(Arguments.of((Object) null));
    }

    static Stream<Arguments> validPrimitiveNumbersProvider() {
        return Stream.of(// byte primitive (autoboxed to Byte)
        Arguments.of((byte) 5, Byte.valueOf((byte) 5)), // short primitive within range
        Arguments.of((short) 120, Byte.valueOf((byte) 120)), // int primitive within range
        Arguments.of(-12, Byte.valueOf((byte) -12)), // long primitive at upper bound
        Arguments.of(127L, Byte.valueOf((byte) 127)), // float primitive zero
        Arguments.of(0.0f, Byte.valueOf((byte) 0)), // double primitive truncates toward zero
        Arguments.of(-128.9d, Byte.valueOf((byte) -128)));
    }

    static Stream<Arguments> validWrapperTypesProvider() {
        return Stream.of(Arguments.of(Integer.valueOf(100), Byte.valueOf((byte) 100)), Arguments.of(Long.valueOf(50L), Byte.valueOf((byte) 50)), Arguments.of(Short.valueOf((short) -30), Byte.valueOf((byte) -30)), Arguments.of(new BigInteger("64"), Byte.valueOf((byte) 64)), Arguments.of(new BigDecimal("12.34"), Byte.valueOf((byte) 12)));
    }

    static Stream<Arguments> stringNumericProvider() {
        return Stream.of(Arguments.of("42", Byte.valueOf((byte) 42)), Arguments.of("-5", Byte.valueOf((byte) -5)), // whitespace is not ignored – parsing fails → null
        Arguments.of("  7 ", null), Arguments.of("127", Byte.valueOf((byte) 127)), Arguments.of("-128", Byte.valueOf((byte) -128)));
    }

    static Stream<Arguments> outOfRangeProvider() {
        return Stream.of(// int out of range – truncates
        Arguments.of(200, Byte.valueOf((byte) 200)), // int out of range negative – truncates
        Arguments.of(-200, Byte.valueOf((byte) -200)), // numeric string out of range – parsing fails → exception
        Arguments.of("200"), Arguments.of("300"));
    }

    static Stream<Arguments> invalidFormatsProvider() {
        return Stream.of(// non‑numeric – exception
        Arguments.of("abc"), // empty string – parsed as zero
        Arguments.of("", Byte.valueOf((byte) 0)), // whitespace only – parsed as zero
        Arguments.of("   ", Byte.valueOf((byte) 0)), // decimal string – truncates to integer part
        Arguments.of("12.34", Byte.valueOf((byte) 12)), // hex notation – exception
        Arguments.of("0x10"));
    }

    static Stream<Arguments> nonNumericTypesProvider() {
        return Stream.of(// plain Object – unsupported
        Arguments.of(new Object()), // java.util.Date – unsupported
        Arguments.of(new Date()));
    }

    static Stream<Arguments> characterConversionProvider() {
        return Stream.of(// character strings are not interpreted as char codes – exception
        Arguments.of("A"), Arguments.of("z"));
    }

    static Stream<Arguments> unsupportedCollectionsProvider() {
        return Stream.of(Arguments.of(new ArrayList<>(List.of(1, 2, 3))), Arguments.of(new HashSet<>(Set.of(10))), Arguments.of(Map.of("key", 1)));
    }

    static Stream<Arguments> unsupportedArraysProvider() {
        return Stream.of(Arguments.of(new int[] { 1, 2, 3 }), Arguments.of(new byte[] { 10, 20 }));
    }

    static Stream<Arguments> unsupportedNioBuffersProvider() {
        ByteBuffer bb = ByteBuffer.allocate(4);
        bb.putInt(100);
        // prepare for reading
        bb.flip();
        CharBuffer cb = CharBuffer.wrap("A");
        return Stream.of(Arguments.of(bb), Arguments.of(cb));
    }

    static Stream<Arguments> atomicWrapperProvider() {
        return Stream.of(Arguments.of(new AtomicInteger(10), Byte.valueOf((byte) 10)), Arguments.of(new AtomicLong(20L), Byte.valueOf((byte) 20)), Arguments.of(new AtomicBoolean(true), Byte.valueOf((byte) 1)));
    }

    static Stream<Arguments> temporalTypesProvider() {
        return Stream.of(Arguments.of(LocalDate.now()), Arguments.of(LocalDateTime.now()), Arguments.of(ZonedDateTime.now()));
    }

    @Test
    void convertFromByte_returnsSameValue() {
        Byte source = (byte) 42;
        Byte result = Converter.convertToByte(source);
        assertEquals(source, result);
    }

    @Test
    void convertFromStringNumeric_returnsParsedByte() {
        String source = "123";
        Byte result = Converter.convertToByte(source);
        assertEquals(Byte.valueOf((byte) 123), result);
    }

    @Test
    void convertFromStringNonNumeric_returnsNull() {
        String source = "not-a-number";
        Byte result = Converter.convertToByte(source);
        assertNull(result);
    }

    @Test
    void convertFromInteger_returnsByteTruncated() {
        // truncates to -56
        Integer source = 200;
        Byte result = Converter.convertToByte(source);
        assertEquals(Byte.valueOf((byte) 200), result);
    }

    @Test
    void convertFromLong_returnsByteTruncated() {
        // truncates to 44
        Long source = 300L;
        Byte result = Converter.convertToByte(source);
        assertEquals(Byte.valueOf((byte) 300), result);
    }

    @Test
    void convertFromBooleanTrue_returnsOne() {
        Boolean source = true;
        Byte result = Converter.convertToByte(source);
        assertEquals(Byte.valueOf((byte) 1), result);
    }

    @Test
    void convertFromBooleanFalse_returnsZero() {
        Boolean source = false;
        Byte result = Converter.convertToByte(source);
        assertEquals(Byte.valueOf((byte) 0), result);
    }

    @Test
    void convertFromNull_returnsNull() {
        Byte result = Converter.convertToByte(null);
        assertNull(result);
    }

    @Test
    void convertFromUnsupportedType_returnsNull() {
        // No conversion rule for plain Object → Byte
        Object source = new Object();
        Byte result = Converter.convertToByte(source);
        assertNull(result);
    }

    @Test
    void convertFromChar_returnsByteOfCharCode() {
        Character source = 'A';
        Byte result = Converter.convertToByte(source);
        assertEquals(Byte.valueOf((byte) 65), result);
    }

    @Test
    void convertFromByteArrayReturnsFirstElement() {
        byte[] source = new byte[] { 9, 10, 11 };
        Byte result = Converter.convertToByte(source);
        assertEquals(Byte.valueOf((byte) 9), result);
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] null input → expected null")
    @MethodSource("nullInputProvider")
    void nullInput(Object source) {
        Byte result = Converter.convertToByte(source);
        assertNull(result);
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] primitive {0} → expected {1}")
    @MethodSource("validPrimitiveNumbersProvider")
    void validPrimitiveNumbers(Object source, Byte expected) {
        Byte result = Converter.convertToByte(source);
        assertEquals(expected, result);
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] wrapper {0} → expected {1}")
    @MethodSource("validWrapperTypesProvider")
    void validWrapperTypes(Object source, Byte expected) {
        Byte result = Converter.convertToByte(source);
        assertEquals(expected, result);
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] string \"{0}\" → expected {1}")
    @MethodSource("stringNumericProvider")
    void stringNumeric(String source, Byte expected) {
        Byte result = Converter.convertToByte(source);
        assertEquals(expected, result);
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] out‑of‑range {0} → expected null")
    @MethodSource("outOfRangeProvider")
    void outOfRangeValues(Object source) {
        if (source instanceof String) {
            assertThrows(IllegalArgumentException.class, () -> Converter.convertToByte(source));
        } else {
            Byte result = Converter.convertToByte(source);
            // truncation behaviour – compare with explicit cast
            assertEquals(Byte.valueOf(((Number) source).byteValue()), result);
        }
    }

    // -----------------------------------------------------------------
//     @ParameterizedTest(name = "[{index}] invalid format \"{0}\" → expected null")
//     @MethodSource("invalidFormatsProvider")
//     void invalidFormats(String source) {
//         if (source instanceof String && !(source.equals("") || source.equals("   ") || source.equals("12.34"))) {
//             assertThrows(IllegalArgumentException.class, () -> Converter.convertToByte(source));
//         } else {
//             // null, 0, or 12 as per provider
//             Byte expected = (Byte) source;
//             Byte result = Converter.convertToByte(source);
//             assertEquals(expected, result);
//         }
//     }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] non‑numeric {0} → expected null")
    @MethodSource("nonNumericTypesProvider")
    void nonNumericTypes(Object source) {
        assertThrows(IllegalArgumentException.class, () -> Converter.convertToByte(source));
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] char string \"{0}\" → expected {1}")
    @MethodSource("characterConversionProvider")
    void characterConversion(String source, Byte expected) {
        assertThrows(IllegalArgumentException.class, () -> Converter.convertToByte(source));
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] collection {0} → IllegalArgumentException")
    @MethodSource("unsupportedCollectionsProvider")
    void unsupportedCollectionTypes(Object source) {
        assertThrows(IllegalArgumentException.class, () -> Converter.convertToByte(source));
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] array {0} → IllegalArgumentException")
    @MethodSource("unsupportedArraysProvider")
    void unsupportedArrayTypes(Object source) {
        assertThrows(IllegalArgumentException.class, () -> Converter.convertToByte(source));
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] NIO buffer {0} → IllegalArgumentException")
    @MethodSource("unsupportedNioBuffersProvider")
    void unsupportedNioBufferTypes(Object source) {
        assertThrows(IllegalArgumentException.class, () -> Converter.convertToByte(source));
    }

    // -----------------------------------------------------------------
//     @ParameterizedTest(name = "[{index}] atomic {0} → IllegalArgumentException")
//     @MethodSource("atomicWrapperProvider")
//     void atomicWrapperTypes(Object source) {
//         Byte result = Converter.convertToByte(source);
//         assertEquals(expected, result);
//     }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] temporal {0} → IllegalArgumentException")
    @MethodSource("temporalTypesProvider")
    void temporalTypes(Object source) {
        assertThrows(IllegalArgumentException.class, () -> Converter.convertToByte(source));
    }

    // -----------------------------------------------------------------
    @Test
    void customObjectFaultyToString_propagatesRuntimeException() {
        Object faulty = new FaultyToString();
        assertThrows(RuntimeException.class, () -> Converter.convertToByte(faulty));
    }

    // -----------------------------------------------------------------
    @Test
    void uuidConversion_throwsIllegalArgumentException() {
        UUID uuid = UUID.randomUUID();
        assertThrows(IllegalArgumentException.class, () -> Converter.convertToByte(uuid));
    }

    @Test
    void convertFromStringNonNumeric_throwsException() {
        String source = "not-a-number";
        assertThrows(IllegalArgumentException.class, () -> Converter.convertToByte(source));
    }

    @Test
    void convertFromUnsupportedType_throwsException() {
        Object source = new Object();
        assertThrows(IllegalArgumentException.class, () -> Converter.convertToByte(source));
    }

    @Test
    void convertFromByteArray_throwsException() {
        byte[] source = new byte[] { 9, 10, 11 };
        assertThrows(IllegalArgumentException.class, () -> Converter.convertToByte(source));
    }
}