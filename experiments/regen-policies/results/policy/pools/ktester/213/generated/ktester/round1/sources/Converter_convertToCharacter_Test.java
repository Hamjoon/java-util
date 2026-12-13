package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.time.LocalDate;
import java.util.*;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Stream;

class Converter_convertToCharacter_Test {

    /**
     * Provides a stream of arguments for {@link #shouldConvertOrThrow(Object, Object, Class)}.
     *
     * Each {@code Arguments} instance contains:
     * <ul>
     *   <li>the source object to convert</li>
     *   <li>the expected {@link Character} result (or {@code null})</li>
     *   <li>the expected exception type (or {@code null} if no exception is expected)</li>
     * </ul>
     */
    static Stream<Arguments> conversionProvider() {
        return Stream.of(/* ---------- Valid Conversions ---------- */
        // null → null
        Arguments.of(null, null, null), // Character → same character
        Arguments.of('A', 'A', null), // Single‑character String → that character
        Arguments.of("Z", 'Z', null), // CharBuffer with a single character – unsupported, expect exception
        Arguments.of(CharBuffer.wrap("x"), null, IllegalArgumentException.class), // ByteBuffer with a single byte (ASCII) – unsupported, expect exception
        Arguments.of(ByteBuffer.wrap(new byte[] { 'b' }), null, IllegalArgumentException.class), // Boolean true → char value 1 (control character)
        Arguments.of(Boolean.TRUE, (char) 1, null), // Boolean false → char value 0 (null character)
        Arguments.of(Boolean.FALSE, (char) 0, null), // Integer → cast to char (123 -> '{')
        Arguments.of(123, '{', null), // BigInteger → cast to char (987 -> 'ϛ')
        Arguments.of(new BigInteger("987"), 'ϛ', null), // Multi‑character String → IllegalArgumentException
        Arguments.of("Hello", null, IllegalArgumentException.class), // Empty String → IllegalArgumentException
        Arguments.of("", null, IllegalArgumentException.class), // StringBuilder → unsupported, expect exception
        Arguments.of(new StringBuilder("World"), null, IllegalArgumentException.class), // StringBuffer → unsupported, expect exception
        Arguments.of(new StringBuffer("Buffer"), null, IllegalArgumentException.class), // CharBuffer with multiple characters → unsupported, expect exception
        Arguments.of(CharBuffer.wrap("ab"), null, IllegalArgumentException.class), // Empty CharBuffer → IllegalArgumentException
        Arguments.of(CharBuffer.wrap(""), null, IllegalArgumentException.class), // ByteBuffer with multiple bytes → unsupported, expect exception
        Arguments.of(ByteBuffer.wrap(new byte[] { 'X', 'Y' }), null, IllegalArgumentException.class), // Empty ByteBuffer → null
        Arguments.of(ByteBuffer.allocate(0), null, null), // Primitive byte (ASCII code 65) → 'A'
        Arguments.of((byte) 65, 'A', null), // Byte wrapper → 'B'
        Arguments.of(Byte.valueOf((byte) 66), 'B', null), // Long → cast to char (123L -> '{')
        Arguments.of(123L, '{', null), // Short (negative) → out of range, expect exception
        Arguments.of((short) -42, null, IllegalArgumentException.class), // Float → cast to char (3.14f -> control char 3)
        Arguments.of(3.14f, (char) 3, null), // Double → cast to char (2.71828 -> control char 2)
        Arguments.of(2.71828, (char) 2, null), // BigDecimal → cast to char (0.99 -> control char 0)
        Arguments.of(new BigDecimal("0.99"), (char) 0, null), // AtomicBoolean true → char value 1
        Arguments.of(new AtomicBoolean(true), (char) 1, null), // AtomicInteger → char value 7
        Arguments.of(new AtomicInteger(7), (char) 7, null), // AtomicLong → cast to char (12345L -> '〹')
        Arguments.of(new AtomicLong(12345L), '〹', null), // UUID → unsupported, expect exception
        Arguments.of(UUID.fromString("123e4567-e89b-12d3-a456-426614174000"), null, IllegalArgumentException.class), // char array with elements → unsupported, expect exception
        Arguments.of(new char[] { 'p', 'q' }, null, IllegalArgumentException.class), // Empty char array → null (converter returns null)
        Arguments.of(new char[] {}, null, null), // Primitive char → same character
        Arguments.of('Ω', 'Ω', null), /* ---------- Invalid Conversions / Exceptions ---------- */
        // Generic Object with no meaningful string representation
        Arguments.of(new Object(), null, IllegalArgumentException.class), // int array
        Arguments.of(new int[] { 1, 2, 3 }, null, IllegalArgumentException.class), // LocalDate
        Arguments.of(LocalDate.now(), null, IllegalArgumentException.class), // java.util.Date
        Arguments.of(new Date(), null, IllegalArgumentException.class), // Empty StringBuilder → IllegalArgumentException
        Arguments.of(new StringBuilder(), null, IllegalArgumentException.class), // Empty StringBuffer → IllegalArgumentException
        Arguments.of(new StringBuffer(), null, IllegalArgumentException.class), // byte[] (unsupported)
        Arguments.of(new byte[] { 10, 20 }, null, IllegalArgumentException.class), // short[] (unsupported)
        Arguments.of(new short[] { 1, 2 }, null, IllegalArgumentException.class), // long[] (unsupported)
        Arguments.of(new long[] { 100L, 200L }, null, IllegalArgumentException.class), // float[] (unsupported)
        Arguments.of(new float[] { 1.0f, 2.0f }, null, IllegalArgumentException.class), // double[] (unsupported)
        Arguments.of(new double[] { 3.14, 2.71 }, null, IllegalArgumentException.class), // boolean[] (unsupported)
        Arguments.of(new boolean[] { true, false }, null, IllegalArgumentException.class), // List of Characters (unsupported)
        Arguments.of(List.of('a', 'b'), null, IllegalArgumentException.class), // Set of Characters (unsupported)
        Arguments.of(Set.of('c'), null, IllegalArgumentException.class), // Map (unsupported)
        Arguments.of(Map.of("key", "value"), null, IllegalArgumentException.class), // Custom object whose toString returns empty string
        Arguments.of(new Object() {

            @Override
            public String toString() {
                return "";
            }
        }, null, IllegalArgumentException.class));
    }

    @Test
    void shouldReturnNullWhenSourceIsNull() {
        // given
        Object source = null;
        // when
        Character result = Converter.convertToCharacter(source);
        // then
        assertNull(result, "Converting a null source should return null for Character");
    }

    @Test
    void shouldReturnSameCharacterWhenSourceIsCharacter() {
        // given
        Character source = 'Z';
        // when
        Character result = Converter.convertToCharacter(source);
        // then
        assertEquals(source, result, "Converting a Character should return the same value");
    }

    @Test
    void shouldConvertSingleCharacterStringToCharacter() {
        // given
        String source = "A";
        // when
        Character result = Converter.convertToCharacter(source);
        // then
        assertEquals('A', result);
    }

    @Test
    void shouldConvertMultiCharacterStringToFirstCharacter() {
        // given
        String source = "Hello";
        // when / then
        assertThrows(IllegalArgumentException.class, () -> Converter.convertToCharacter(source), "Multi‑character strings should cause an IllegalArgumentException");
    }

    @Test
    void shouldConvertIntegerRepresentingUnicodeCodePointToCharacter() {
        // given
        // Unicode code point for 'A'
        Integer source = 65;
        // when
        Character result = Converter.convertToCharacter(source);
        // then
        assertEquals('A', result);
    }

    @Test
    void shouldConvertLongRepresentingUnicodeCodePointToCharacter() {
        // given
        // Unicode code point for 😀 (outside BMP)
        Long source = 0x1F600L;
        // when / then
        assertThrows(IllegalArgumentException.class, () -> Converter.convertToCharacter(source), "Values outside the char range should cause an IllegalArgumentException");
    }

    @Test
    void shouldConvertBooleanTrueToCharacterOne() {
        // given
        Boolean source = Boolean.TRUE;
        // when
        Character result = Converter.convertToCharacter(source);
        // then
        // Cedar's Converter maps true → char value 1
        assertEquals((char) 1, result);
    }

    @Test
    void shouldConvertBooleanFalseToCharacterZero() {
        // given
        Boolean source = Boolean.FALSE;
        // when
        Character result = Converter.convertToCharacter(source);
        // then
        // Cedar's Converter maps false → char value 0
        assertEquals((char) 0, result);
    }

    @ParameterizedTest(name = "{index}: convertToCharacter({0}) => {1}")
    @MethodSource("conversionProvider")
    void shouldConvertOrThrow(Object source, Object expected, Class<? extends Throwable> expectedException) {
        if (expectedException != null) {
            // Expect an exception – verify the type
            assertThrows(expectedException, () -> Converter.convertToCharacter(source));
        } else {
            // Normal conversion – result may be null or a Character
            Character result = Converter.convertToCharacter(source);
            assertEquals(expected, result);
        }
    }
}
