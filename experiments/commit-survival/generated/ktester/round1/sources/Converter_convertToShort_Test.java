package com.cedarsoftware.util;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Stream;
import com.cedarsoftware.util.convert.Converter;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class Converter_convertToShort_Test {

    /**
     * Supplies the data for {@link #convertToShort_ValidConversions(Object, Short)}.
     * Each {@code Arguments} instance contains:
     * <ul>
     *   <li>the source object to convert</li>
     *   <li>the expected {@link Short} result</li>
     * </ul>
     */
    static Stream<Arguments> validConversionProvider() {
        return Stream.of(// null → null
        Arguments.of(null, null), // Short instance – unchanged
        Arguments.of(Short.valueOf((short) 123), Short.valueOf((short) 123)), // Integer within range
        Arguments.of(Integer.valueOf(123), Short.valueOf((short) 123)), // Long within range
        Arguments.of(Long.valueOf(12_345L), Short.valueOf((short) 12_345)), // Byte (auto‑widened)
        Arguments.of(Byte.valueOf((byte) 10), Short.valueOf((short) 10)), // Double – fractional part discarded
        Arguments.of(Double.valueOf(123.45), Short.valueOf((short) 123)), // Float – fractional part discarded
        Arguments.of(Float.valueOf(123.9f), Short.valueOf((short) 123)), // BigDecimal – numeric string constructor
        Arguments.of(new BigDecimal("123"), Short.valueOf((short) 123)), // BigInteger – numeric string constructor
        Arguments.of(new BigInteger("12345"), Short.valueOf((short) 12345)), // String containing a valid short number
        Arguments.of("12345", Short.valueOf((short) 12345)), // String representing Short.MIN_VALUE
        Arguments.of("-32768", Short.valueOf(Short.MIN_VALUE)), // String representing Short.MAX_VALUE
        Arguments.of("32767", Short.valueOf(Short.MAX_VALUE)), // Boolean true → 1
        Arguments.of(Boolean.TRUE, Short.valueOf((short) 1)), // Boolean false → 0
        Arguments.of(Boolean.FALSE, Short.valueOf((short) 0)), // Character 'A' (Unicode 65)
        Arguments.of('A', Short.valueOf((short) 65)), // AtomicInteger
        Arguments.of(new AtomicInteger(5), Short.valueOf((short) 5)), // AtomicLong
        Arguments.of(new AtomicLong(5L), Short.valueOf((short) 5)));
    }

    static Stream<Arguments> outOfRangeProvider() {
        return Stream.of(// Integer larger than Short.MAX_VALUE
        Arguments.of(Integer.valueOf(32768)), // Integer smaller than Short.MIN_VALUE
        Arguments.of(Integer.valueOf(-32769)), // Long larger than Short.MAX_VALUE
        Arguments.of(Long.valueOf(32768L)), // Long smaller than Short.MIN_VALUE
        Arguments.of(Long.valueOf(-32769L)), // BigInteger overflow
        Arguments.of(new BigInteger("40000")), // BigInteger underflow
        Arguments.of(new BigInteger("-40000")));
    }

//     @Test
//     void convertNullReturnsNull() {
//         assertNull(Converter.convertToShort(null), "Converting null should return null");
//     }

//     @Test
//     void convertShortReturnsSameValue() {
//         Short src = 123;
//         Short result = Converter.convertToShort(src);
//         assertEquals(src, result);
//     }

//     @Test
//     void convertIntegerWithinRange() {
//         Integer src = 12345;
//         Short expected = src.shortValue();
//         Short result = Converter.convertToShort(src);
//         assertEquals(expected, result);
//     }

//     @Test
//     void convertLongWithinRange() {
//         Long src = 12_345L;
//         Short expected = src.shortValue();
//         Short result = Converter.convertToShort(src);
//         assertEquals(expected, result);
//     }

//     @Test
//     void convertByte() {
//         Byte src = 42;
//         Short expected = src.shortValue();
//         Short result = Converter.convertToShort(src);
//         assertEquals(expected, result);
//     }

//     @Test
//     void convertDouble() {
//         Double src = 123.0;
//         Short expected = src.shortValue();
//         Short result = Converter.convertToShort(src);
//         assertEquals(expected, result);
//     }

//     @Test
//     void convertFloat() {
//         Float src = 123.0f;
//         Short expected = src.shortValue();
//         Short result = Converter.convertToShort(src);
//         assertEquals(expected, result);
//     }

//     @Test
//     void convertBigDecimal() {
//         BigDecimal src = new BigDecimal("12345");
//         Short expected = src.shortValue();
//         Short result = Converter.convertToShort(src);
//         assertEquals(expected, result);
//     }

//     @Test
//     void convertBigInteger() {
//         BigInteger src = new BigInteger("12345");
//         Short expected = src.shortValue();
//         Short result = Converter.convertToShort(src);
//         assertEquals(expected, result);
//     }

//     @Test
//     void convertStringNumeric() {
//         String src = "12345";
//         Short expected = Short.valueOf((short) 12345);
//         Short result = Converter.convertToShort(src);
//         assertEquals(expected, result);
//     }

//     @Test
//     void convertBooleanTrue() {
//         Boolean src = Boolean.TRUE;
//         Short expected = 1;
//         Short result = Converter.convertToShort(src);
//         assertEquals(expected, result);
//     }

//     @Test
//     void convertBooleanFalse() {
//         Boolean src = Boolean.FALSE;
//         Short expected = 0;
//         Short result = Converter.convertToShort(src);
//         assertEquals(expected, result);
//     }

//     @Test
//     void convertCharacter() {
//         Character src = 'A';
//         Short expected = (short) src.charValue();
//         Short result = Converter.convertToShort(src);
//         assertEquals(expected, result);
//     }

//     @Test
//     void convertIntegerOutOfRangeThrows() {
//         Integer src = Integer.valueOf(200_000);
//         assertThrows(IllegalArgumentException.class, () -> Converter.convertToShort(src));
//     }

//     @Test
//     void convertLongOutOfRangeThrows() {
//         Long src = Long.valueOf(200_000L);
//         assertThrows(IllegalArgumentException.class, () -> Converter.convertToShort(src));
//     }

//     @Test
//     void convertBigIntegerOutOfRangeThrows() {
//         BigInteger src = new BigInteger("200000");
//         assertThrows(IllegalArgumentException.class, () -> Converter.convertToShort(src));
//     }

//     @Test
//     void convertStringNonNumericThrows() {
//         String src = "not-a-number";
//         assertThrows(NumberFormatException.class, () -> Converter.convertToShort(src));
//     }

    /**
     * Parameterised test that verifies successful conversion of a variety of
     * source objects to {@link Short}. The expected value is either the same
     * numeric value (when the source already fits in a short) or the truncated
     * value for floating‑point numbers.
     */
//     @ParameterizedTest(name = "[{index}] convertToShort({0}) => {1}")
//     @MethodSource("validConversionProvider")
//     void convertToShort_ValidConversions(Object source, Short expected) {
//         Short actual = Converter.convertToShort(source);
//         assertEquals(expected, actual, () -> "Conversion of " + source + " should yield " + expected);
//     }

    /**
     * Values that exceed the {@code short} range must cause an
     * {@link IllegalArgumentException}. The test is parameterised to cover both
     * overflow and underflow scenarios.
     */
//     @ParameterizedTest(name = "[{index}] convertToShort({0}) throws IllegalArgumentException")
//     @MethodSource("outOfRangeProvider")
//     void convertToShort_OutOfRangeThrows(Object source) {
//         assertThrows(IllegalArgumentException.class, () -> Converter.convertToShort(source), () -> "Converting out‑of‑range value " + source + " should throw IllegalArgumentException");
//     }

    /**
     * Non‑numeric strings must cause a {@link NumberFormatException} when
     * conversion to {@link Short} is attempted.
     */
//     @ParameterizedTest(name = "[{index}] convertToShort(\"{0}\") throws NumberFormatException")
//     @ValueSource(strings = { "abc", "", "123abc", "12.34", "   ", "\n" })
//     void convertToShort_InvalidStringThrows(String source) {
//         assertThrows(NumberFormatException.class, () -> Converter.convertToShort(source), () -> "Converting non‑numeric string \"" + source + "\" should throw NumberFormatException");
//     }
}