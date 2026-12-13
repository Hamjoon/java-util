package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.nio.CharBuffer;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class StringConversions_toCharacterArray_Test {

    /**
     * Mocked Converter – not used by the method but required for the signature.
     */
    @Mock
    private Converter converter;

    private static Stream<Arguments> normalConversionProvider() {
        return Stream.of(// Simple java.lang.String
        Arguments.of("Hello", new Character[] { 'H', 'e', 'l', 'l', 'o' }), // StringBuilder implements CharSequence
        Arguments.of(new StringBuilder("ABC"), new Character[] { 'A', 'B', 'C' }), // CharBuffer also implements CharSequence
        Arguments.of(CharBuffer.wrap("xyz"), new Character[] { 'x', 'y', 'z' }), // Empty CharSequence yields an empty array
        Arguments.of("", new Character[] {}), // Emoji represented by a surrogate pair – two Character entries
        Arguments.of("\uD83D\uDE00", new Character[] { '\uD83D', '\uDE00' }));
    }

    @Test
    void toCharacterArray_fromString_returnsCorrectArray() {
        // GIVEN
        String source = "Hello";
        // WHEN
        Character[] result = StringConversions.toCharacterArray(source, converter);
        // THEN
        assertNotNull(result, "Result should not be null");
        assertEquals(source.length(), result.length, "Array length should match source length");
        for (int i = 0; i < source.length(); i++) {
            assertEquals(source.charAt(i), result[i].charValue(), "Character at index " + i + " should match");
        }
    }

    @Test
    void toCharacterArray_fromStringBuilder_returnsCorrectArray() {
        // GIVEN
        StringBuilder sb = new StringBuilder("World");
        // WHEN
        Character[] result = StringConversions.toCharacterArray(sb, converter);
        // THEN
        assertNotNull(result);
        assertEquals(sb.length(), result.length);
        for (int i = 0; i < sb.length(); i++) {
            assertEquals(sb.charAt(i), result[i].charValue(), "Character at index " + i + " should match");
        }
    }

    @Test
    void toCharacterArray_nullSource_throwsNullPointerException() {
        // GIVEN
        Object source = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> StringConversions.toCharacterArray(source, converter), "Calling with null should throw NullPointerException");
    }

    @Test
    void toCharacterArray_nonCharSequenceSource_throwsClassCastException() {
        // GIVEN
        // does not implement CharSequence
        Integer source = 12345;
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> StringConversions.toCharacterArray(source, converter), "Calling with a non‑CharSequence should throw ClassCastException");
    }

    /* -------------------------------------------------------------
     * Normal conversion test cases (String, StringBuilder, CharBuffer,
     * empty string and surrogate pair)
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] from={0}")
    @MethodSource("normalConversionProvider")
    void toCharacterArray_normalConversions(Object source, Character[] expected) {
        // WHEN
        Character[] result = StringConversions.toCharacterArray(source, converter);
        // THEN
        assertArrayEquals(expected, result, () -> "Conversion of " + source + " should produce the expected Character[]");
    }

    /* -------------------------------------------------------------
     * Custom CharSequence edge cases
     * ------------------------------------------------------------- */
    @Test
    void toCharacterArray_customCharSequence_negativeLength_throwsNegativeArraySizeException() {
        // GIVEN: a CharSequence that reports a negative length
        CharSequence badLength = new CharSequence() {

            @Override
            public int length() {
                return -1;
            }

            @Override
            public char charAt(int index) {
                return 'a';
            }

            @Override
            public CharSequence subSequence(int start, int end) {
                return this;
            }

            @Override
            public String toString() {
                return "";
            }
        };
        // WHEN / THEN
        assertThrows(NegativeArraySizeException.class, () -> StringConversions.toCharacterArray(badLength, converter), "Negative length should cause NegativeArraySizeException");
    }

    @Test
    void toCharacterArray_customCharSequence_charAtThrows_throwsIndexOutOfBoundsException() {
        // GIVEN: a CharSequence with valid length but a charAt that always throws
        CharSequence throwingCharAt = new CharSequence() {

            @Override
            public int length() {
                return 5;
            }

            @Override
            public char charAt(int index) {
                throw new IndexOutOfBoundsException("forced");
            }

            @Override
            public CharSequence subSequence(int start, int end) {
                return this;
            }

            @Override
            public String toString() {
                return "";
            }
        };
        // WHEN / THEN
        assertThrows(IndexOutOfBoundsException.class, () -> StringConversions.toCharacterArray(throwingCharAt, converter), "charAt throwing should propagate IndexOutOfBoundsException");
    }
}
