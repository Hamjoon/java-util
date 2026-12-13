package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.*;
import static org.mockito.Mockito.*;
import java.math.BigDecimal;
import java.math.BigInteger;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
class NumberConversions_toByte_Test {

    /**
     * A mock {@link Converter} – the implementation does not use it.
     */
    @Mock
    Converter mockConverter;

    /**
     * Real {@link Converter} instance that could be used if needed.
     */
    static Converter realConverter;

    @BeforeEach
    void setupBeforeEach() {
        // Reset the mock before each test to avoid interaction bleed‑over.
        Mockito.reset(mockConverter);
    }

    static Stream<Arguments> validNumberConversionsProvider() {
        return Stream.of(arguments(Byte.valueOf((byte) 5), (byte) 5, "Converts a Byte instance to its byte value; expects exact same value."), arguments(Short.valueOf((short) 123), (byte) 123, "Converts a Short within byte range; expects lower 8 bits (123)."), arguments(Integer.valueOf(200), (byte) -56, "Converts an Integer outside signed byte range; byteValue() wraps (200 -> -56)."), arguments(Long.valueOf(1024L), (byte) 0, "Converts a Long where low 8 bits are zero (1024 -> 0)."), arguments(Float.valueOf(12.34f), (byte) 12, "Converts a Float; fractional part is truncated, result fits in byte."), arguments(Double.valueOf(-45.67), (byte) -45, "Converts a Double; fractional part is truncated, negative value preserved."), arguments(new BigInteger("300"), (byte) 44, "Converts a BigInteger; 300 mod 256 = 44."), arguments(new BigDecimal("-130"), (byte) 126, "Converts a BigDecimal; -130 mod 256 = 126."));
    }

    static Stream<Arguments> invalidInputsProvider() {
        return Stream.of(arguments("not a number", ClassCastException.class, "Passing a non‑Number object should cause a ClassCastException."), arguments(null, NullPointerException.class, "Passing null as the source object should cause a NullPointerException when casting."));
    }

    static Stream<Arguments> boundaryValuesProvider() {
        return Stream.of(arguments(Byte.valueOf(Byte.MAX_VALUE), (byte) 127, "Maximum positive byte value should be returned unchanged."), arguments(Byte.valueOf(Byte.MIN_VALUE), (byte) -128, "Minimum (most negative) byte value should be returned unchanged."), arguments(Integer.valueOf(Integer.MAX_VALUE), (byte) -1, "Integer.MAX_VALUE (0x7fffffff) low 8 bits are 0xff, which as signed byte is -1."), arguments(Integer.valueOf(Integer.MIN_VALUE), (byte) 0, "Integer.MIN_VALUE low 8 bits are 0x00, resulting in 0."), arguments(Long.valueOf(Long.MAX_VALUE), (byte) -1, "Long.MAX_VALUE low 8 bits are 0xff, which converts to -1."), arguments(Long.valueOf(Long.MIN_VALUE), (byte) -128, "Long.MIN_VALUE low 8 bits are 0x80, which as signed byte is -128."));
    }

    @Test
    void toByte_fromByte_returnsSameValue() {
        Byte source = 10;
        byte result = NumberConversions.toByte(source, mockConverter);
        assertEquals((byte) 10, result);
    }

    @Test
    void toByte_fromIntegerOverflow_wrapsCorrectly() {
        // 130 -> -126 when cast to byte
        Integer source = 130;
        byte result = NumberConversions.toByte(source, mockConverter);
        assertEquals((byte) -126, result);
    }

    @Test
    void toByte_fromLongMaximumByteValue() {
        // 255 -> -1 as byte
        Long source = 255L;
        byte result = NumberConversions.toByte(source, mockConverter);
        assertEquals((byte) -1, result);
    }

    @Test
    void toByte_fromDoubleTruncatesFraction() {
        // truncates to 12
        Double source = 12.9;
        byte result = NumberConversions.toByte(source, mockConverter);
        assertEquals((byte) 12, result);
    }

    @Test
    void toByte_fromBigDecimalWithinRange() {
        BigDecimal source = new BigDecimal("123");
        byte result = NumberConversions.toByte(source, mockConverter);
        assertEquals((byte) 123, result);
    }

    @Test
    void toByte_fromBigIntegerWithinRange() {
        BigInteger source = new BigInteger("127");
        byte result = NumberConversions.toByte(source, mockConverter);
        assertEquals((byte) 127, result);
    }

    @Test
    void toByte_fromBigIntegerOverflow_wraps() {
        // 130 -> -126 as byte
        BigInteger source = new BigInteger("130");
        byte result = NumberConversions.toByte(source, mockConverter);
        assertEquals((byte) -126, result);
    }

    @Test
    void toByte_nullSource_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> NumberConversions.toByte(null, mockConverter));
    }

    @Test
    void toByte_nonNumberSource_throwsClassCastException() {
        String source = "not a number";
        assertThrows(ClassCastException.class, () -> NumberConversions.toByte(source, mockConverter));
    }

    /**
     * Covers the "Valid Number conversions" group from the JSON specification.
     * All inputs are {@link Number} instances; the expected result is the
     * signed byte value produced by {@code Number.byteValue()} (i.e. low‑order
     * 8 bits with two's‑complement sign extension).
     */
    @ParameterizedTest(name = "{2}")
    @MethodSource("validNumberConversionsProvider")
    void toByte_validNumberConversions(Object from, byte expected, String description) {
        // The converter argument is irrelevant; we pass {@code null} to match the
        // JSON test data.  Using {@code mockConverter} would also be fine.
        byte result = NumberConversions.toByte(from, null);
        assertEquals(expected, result, description);
    }

    /**
     * Covers the "Invalid inputs" group.  The method should throw the
     * appropriate exception when the source object is not a {@link Number}
     * or is {@code null}.
     */
    @ParameterizedTest(name = "{2}")
    @MethodSource("invalidInputsProvider")
    void toByte_invalidInputs(Object from, Class<? extends Throwable> expectedException, String description) {
        assertThrows(expectedException, () -> NumberConversions.toByte(from, null), description);
    }

    /**
     * Covers the "Boundary values" group.  These tests verify correct handling
     * of extreme numeric values where the low‑order byte may be 0xFF, 0x80, etc.
     */
    @ParameterizedTest(name = "{2}")
    @MethodSource("boundaryValuesProvider")
    void toByte_boundaryValues(Object from, byte expected, String description) {
        byte result = NumberConversions.toByte(from, null);
        assertEquals(expected, result, description);
    }
}
