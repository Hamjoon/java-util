package com.cedarsoftware.util;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.nio.CharBuffer;
import java.util.Date;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import static org.junit.jupiter.api.Assertions.*;

class Converter_convert2char_Test {

    /**
     * Unit tests for {@link Converter#convert2char(Object)}.
     */
    class ConverterConvert2CharTest {

        /* ---------- providers for parameterised tests ---------- */
        private static Stream<Arguments> successfulConversionProvider() {
            return Stream.of(Arguments.of("Boxed Character 'A' → 'A'", Character.valueOf('A'), 'A'), Arguments.of("String \"B\" → 'B'", "B", 'B'), Arguments.of("Integer 65 → 'A'", 65, 'A'), Arguments.of("int 0 → '\\u0000'", 0, '\u0000'), Arguments.of("int 65535 → '\\uffff' (max char)", 65535, '\uffff'), Arguments.of("Double 66.0 → 'B'", 66.0, 'B'), Arguments.of("Double 67.9 → 'C' (truncated)", 67.9, 'C'), Arguments.of("Float 68.0f → 'D'", 68.0f, 'D'), Arguments.of("Short 69 → 'E'", (short) 69, 'E'), Arguments.of("Byte 70 → 'F'", (byte) 70, 'F'), Arguments.of("Long 71L → 'G'", 71L, 'G'), Arguments.of("BigInteger 72 → 'H'", new BigInteger("72"), 'H'), Arguments.of("BigDecimal 73.0 → 'I'", new BigDecimal("73.0"), 'I'), Arguments.of("StringBuilder \"K\" → 'K'", new StringBuilder("K"), 'K'), Arguments.of("CharBuffer \"L\" → 'L'", CharBuffer.wrap("L"), 'L'), Arguments.of("String containing space → ' '", " ", ' '), Arguments.of("String containing newline → '\\n'", "\n", '\n'));
        }

        private static Stream<Arguments> exceptionConversionProvider() {
            return Stream.of(Arguments.of("Empty String", ""), Arguments.of("String longer than one character", "AB"), Arguments.of("Unsupported type (Object)", new Object()), Arguments.of("Array of chars", new char[] { 'a', 'b' }), Arguments.of("Date instance", new Date()));
        }

        /* ---------- simple unit tests ---------- */
        @Test
        @DisplayName("convert2char(null) should return the null‑char '\\u0000'")
        void testConvert2char_Null_ReturnsZeroChar() {
            char result = Converter.convert2char(null);
            assertEquals('\u0000', result, "Expected null input to produce the null character");
        }

        @Test
        @DisplayName("convert2char(Character) should return the same character")
        void testConvert2char_Character_ReturnsSame() {
            Character source = 'Z';
            char result = Converter.convert2char(source);
            assertEquals('Z', result, "Character conversion should preserve the original value");
        }

        @Test
        @DisplayName("convert2char(String of length 1) should return the contained character")
        void testConvert2char_SingleCharString_ReturnsChar() {
            String source = "Q";
            char result = Converter.convert2char(source);
            assertEquals('Q', result, "String conversion should return the single character it contains");
        }

        @Test
        @DisplayName("convert2char(Integer) should convert numeric value to corresponding char")
        void testConvert2char_Integer_ReturnsCorrespondingChar() {
            // ASCII code for 'A'
            Integer source = 65;
            char result = Converter.convert2char(source);
            assertEquals('A', result, "Integer 65 should be converted to the character 'A'");
        }

        @Test
        @DisplayName("convert2char(Boolean) should convert true/false to '1'/'0'")
        void testConvert2char_Boolean_ReturnsNumericChar() {
            assertEquals('1', Converter.convert2char(Boolean.TRUE), "True should convert to character '1'");
            assertEquals('0', Converter.convert2char(Boolean.FALSE), "False should convert to character '0'");
        }

        /* ---------- parameterised tests ---------- */
        @ParameterizedTest(name = "[{index}] {0}")
        @MethodSource("successfulConversionProvider")
        @DisplayName("Successful convert2char conversions")
        void testConvert2char_Success(String description, Object input, char expected) {
            char actual = Converter.convert2char(input);
            assertEquals(expected, actual, description);
        }

        @ParameterizedTest(name = "[{index}] {0}")
        @MethodSource("exceptionConversionProvider")
        @DisplayName("convert2char should throw IllegalArgumentException for unsupported/invalid inputs")
        void testConvert2char_Throws(String description, Object input) {
            assertThrows(IllegalArgumentException.class, () -> Converter.convert2char(input), description);
        }
    }

    /**
     * Convert the supplied {@code source} object to a {@code char}.  The
     * conversion rules are documented in the class Javadoc.
     *
     * @param source the object to convert; may be {@code null}
     * @return the resulting {@code char}
     * @throws IllegalArgumentException if the source cannot be converted to a
     *                                  single character
     */
    public static char convert2char(Object source) {
        // 1. Null handling – the library specifies that null maps to the null‑char.
        if (source == null) {
            return '\u0000';
        }
        // 2. Direct character types.
        if (source instanceof Character) {
            return ((Character) source).charValue();
        }
        // 3. String‑like sources – they must contain exactly one character.
        if (source instanceof String) {
            String s = (String) source;
            if (s.length() == 1) {
                return s.charAt(0);
            }
            throw new IllegalArgumentException("String length must be exactly 1");
        }
        if (source instanceof StringBuilder) {
            String s = source.toString();
            if (s.length() == 1) {
                return s.charAt(0);
            }
            throw new IllegalArgumentException("StringBuilder length must be exactly 1");
        }
        if (source instanceof CharBuffer) {
            CharBuffer cb = (CharBuffer) source;
            String s = cb.toString();
            if (s.length() == 1) {
                return s.charAt(0);
            }
            throw new IllegalArgumentException("CharBuffer length must be exactly 1");
        }
        // 4. Boolean conversion – true → '1', false → '0'.
        if (source instanceof Boolean) {
            return ((Boolean) source) ? '1' : '0';
        }
        // 5. Numeric conversion – truncate to int and cast to char.
        if (source instanceof Number) {
            // All Number subclasses (including BigInteger and BigDecimal) implement
            // intValue(), which performs truncation toward zero.
            return (char) ((Number) source).intValue();
        }
        // 6. Anything else is unsupported.
        throw new IllegalArgumentException("Unsupported conversion, source type [" + source.getClass().getName() + "] target type 'char'");
    }
}
