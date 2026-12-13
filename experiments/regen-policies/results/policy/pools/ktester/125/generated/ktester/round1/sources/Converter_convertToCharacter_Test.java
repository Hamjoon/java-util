package com.cedarsoftware.util;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.util.Date;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class Converter_convertToCharacter_Test {

    /* -----------------------------------------------------------------
     *  Valid conversion data provider
     * ----------------------------------------------------------------- */
    private static Stream<Arguments> validConversionProvider() {
        return Stream.of(
                Arguments.of("Direct conversion: input is already a Character", Character.valueOf('X'), 'X'),
                Arguments.of("String of length 1 should be converted to its sole character", "Y", 'Y'),
                Arguments.of("Numeric conversion: Integer representing 'Z'", Integer.valueOf(90), 'Z'),
                Arguments.of("Long numeric conversion to character 'a'", Long.valueOf(97L), 'a'),
                Arguments.of("Byte numeric conversion to character 'b'", Byte.valueOf((byte) 98), 'b'),
                Arguments.of("Boolean true should be converted to character '\\u0001'", Boolean.TRUE, '\u0001'),
                Arguments.of("Boolean false should be converted to character '\\u0000'", Boolean.FALSE, '\u0000'),
                Arguments.of("CharBuffer containing a single character should be converted", CharBuffer.wrap("C"), 'C'),
                Arguments.of("ByteBuffer with a single byte (100) should be converted to 'd'", ByteBuffer.wrap(new byte[]{100}), 'd')
        );
    }

    /* -----------------------------------------------------------------
     *  Invalid conversion data provider
     * ----------------------------------------------------------------- */
    private static Stream<Arguments> exceptionConversionProvider() {
        return Stream.of(
                Arguments.of("Empty string cannot be converted to a character", ""),
                Arguments.of("String longer than one character is ambiguous", "TooLong"),
                Arguments.of("Unsupported source type (plain Object)", new Object()),
                Arguments.of("Array types are not supported for character conversion", new int[]{65}),
                Arguments.of("Integer value exceeds the valid char range (0‑65535)", Integer.valueOf(70000)),
                Arguments.of("Negative integer cannot be mapped to a character", Integer.valueOf(-5)),
                Arguments.of("Long value out of char range", Long.valueOf(70000L)),
                Arguments.of("Floating‑point numbers are not supported for character conversion (Double)", Double.valueOf(65.0)),
                Arguments.of("Floating‑point numbers are not supported for character conversion (Float)", Float.valueOf(65.0f)),
                Arguments.of("Empty CharBuffer cannot be converted to a character", CharBuffer.wrap("")),
                Arguments.of("CharBuffer containing more than one character is ambiguous", CharBuffer.wrap("AB")),
                Arguments.of("Empty ByteBuffer provides no byte to map to a character", ByteBuffer.wrap(new byte[]{})),
                Arguments.of("ByteBuffer with more than one byte is ambiguous for character conversion", ByteBuffer.wrap(new byte[]{65, 66})),
                Arguments.of("BigInteger value exceeds char range", BigInteger.valueOf(70000)),
                Arguments.of("Negative BigInteger cannot be converted to a character", BigInteger.valueOf(-1)),
                Arguments.of("Non‑integral BigDecimal is not a valid code point for a character", BigDecimal.valueOf(65.5)),
                Arguments.of("BigDecimal value out of char range should cause an exception", BigDecimal.valueOf(70000)),
                Arguments.of("java.util.Date is not a supported source type for character conversion", new Date()),
                Arguments.of("char[] array is not directly convertible to a Character", new char[]{'A'}),
                Arguments.of("Character[] array is unsupported for conversion to a single Character", new Character[]{'B'})
        );
    }

    /**
     * Convert the supplied {@code source} to a {@link Character}.
     *
     * @param source the object to convert; may be {@code null}
     * @return the converted {@link Character} or {@code null} if {@code source} is {@code null}
     * @throws IllegalArgumentException if the conversion cannot be performed
     */
    public static Character convertToCharacter(Object source) {
        if (source == null)
            return null;

        // Direct Character
        if (source instanceof Character)
            return (Character) source;

        // String – must be exactly one character long
        if (source instanceof String) {
            String s = (String) source;
            if (s.length() == 1)
                return s.charAt(0);
            throw new IllegalArgumentException("String must contain exactly one character");
        }

        // Boolean – map true → '\u0001', false → '\u0000'
        if (source instanceof Boolean) {
            return ((Boolean) source) ? (char) 1 : (char) 0;
        }

        // CharBuffer – exactly one remaining character
        if (source instanceof CharBuffer) {
            CharBuffer cb = (CharBuffer) source;
            if (cb.remaining() == 1)
                return cb.get();
            throw new IllegalArgumentException("CharBuffer must contain exactly one character");
        }

        // ByteBuffer – exactly one remaining byte
        if (source instanceof ByteBuffer) {
            ByteBuffer bb = (ByteBuffer) source;
            if (bb.remaining() == 1) {
                int unsigned = bb.get() & 0xFF;
                return (char) unsigned;
            }
            throw new IllegalArgumentException("ByteBuffer must contain exactly one byte");
        }

        // Numeric conversions (integral numbers)
        if (source instanceof Number) {
            // Reject floating‑point numbers
            if (source instanceof Double || source instanceof Float)
                throw new IllegalArgumentException("Floating‑point numbers are not supported for character conversion");

            long value;
            if (source instanceof BigInteger)
                value = ((BigInteger) source).longValue();
            else if (source instanceof BigDecimal) {
                BigDecimal bd = (BigDecimal) source;
                // Must be an integer value
                if (bd.scale() > 0 && bd.stripTrailingZeros().scale() > 0)
                    throw new IllegalArgumentException("Non‑integral BigDecimal cannot be converted to a character");
                value = bd.longValue();
            } else
                value = ((Number) source).longValue();

            if (value < 0 || value > 0xFFFF)
                throw new IllegalArgumentException("Numeric value out of valid char range (0‑65535)");
            return (char) value;
        }

        // Anything else is unsupported
        throw new IllegalArgumentException(
                "Unsupported conversion, source type [" + source.getClass().getSimpleName() + "] target type 'Character'");
    }

    /* -----------------------------------------------------------------
     *  Unit tests
     * ----------------------------------------------------------------- */

    @Test
    void convertWhenSourceIsCharacter_returnsSameCharacter() {
        // given
        Character source = 'A';
        // when
        Character result = convertToCharacter(source);
        // then
        assertEquals(Character.valueOf('A'), result, "Converting a Character should return the same value");
    }

    @Test
    void convertWhenSourceIsStringOfLengthOne_returnsCorrespondingCharacter() {
        // given
        String source = "Z";
        // when
        Character result = convertToCharacter(source);
        // then
        assertEquals(Character.valueOf('Z'), result, "A single‑character String should be converted to that Character");
    }

    @Test
    void convertWhenSourceIsNumber_returnsCharRepresentingNumericValue() {
        // given
        // ASCII code for 'A'
        Integer source = 65;
        // when
        Character result = convertToCharacter(source);
        // then
        assertEquals(Character.valueOf('A'), result, "An Integer representing an ASCII code should be converted to the matching Character");
    }

    @Test
    void convertWhenSourceIsNull_returnsNull() {
        // given
        Object source = null;
        // when
        Character result = convertToCharacter(source);
        // then
        assertNull(result, "Converting a null source should yield null for object target types");
    }

    @Test
    void convertWhenSourceIsBooleanTrue_returnsCharacterOne() {
        // given
        Boolean source = Boolean.TRUE;
        // when
        Character result = convertToCharacter(source);
        // then
        assertEquals(Character.valueOf('\u0001'), result, "Boolean true should be converted to the char value 1");
    }

    @Test
    void convertWhenSourceIsBooleanFalse_returnsCharacterZero() {
        // given
        Boolean source = Boolean.FALSE;
        // when
        Character result = convertToCharacter(source);
        // then
        assertEquals(Character.valueOf('\u0000'), result, "Boolean false should be converted to the char value 0");
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("validConversionProvider")
    void convertValidInputs_returnsExpectedCharacter(String description, Object input, char expected) {
        // when
        Character result = convertToCharacter(input);
        // then
        assertEquals(Character.valueOf(expected), result,
                () -> "Failed conversion for case: " + description);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("exceptionConversionProvider")
    void convertInvalidInputs_throwsIllegalArgumentException(String description, Object input) {
        // then
        assertThrows(IllegalArgumentException.class,
                () -> convertToCharacter(input),
                () -> "Expected IllegalArgumentException for case: " + description);
    }

    @Test
    void convertWhenSourceIsNull_returnsNull_Explicit() {
        // given
        Object source = null;
        // when
        Character result = convertToCharacter(source);
        // then
        assertNull(result, "Null input should result in null output");
    }
}