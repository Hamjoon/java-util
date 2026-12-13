package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class CharacterArrayConversions_toStringBuffer_Test {

    @Mock
    private Converter // Converter is not used by the method but must be supplied
    mockConverter;

    /**
     * Creates a {@code Character[]} from an array of string literals.
     * The literal {@code "null"} (case‑sensitive) is interpreted as a
     * {@code null} element; any other string must contain exactly one
     * Unicode code point and is converted to the corresponding {@code Character}.
     */
    private static Character[] toCharacterArray(String[] literals) {
        Character[] result = new Character[literals.length];
        for (int i = 0; i < literals.length; i++) {
            if ("null".equals(literals[i])) {
                result[i] = null;
            } else {
                // literals[i] may be a Unicode escape like "\u0000" – the Java compiler already resolves it.
                result[i] = literals[i].charAt(0);
            }
        }
        return result;
    }

    private static Stream<Arguments> normalConversionProvider() {
        return Stream.of(// ["a","b","c"] -> "abc"
        Arguments.of(toCharacterArray(new String[] { "a", "b", "c" }), "abc"), // [] -> ""
        Arguments.of(toCharacterArray(new String[] {}), ""), // [null,"x"] -> "nullx"
        Arguments.of(toCharacterArray(new String[] { "null", "x" }), "nullx"));
    }

    @Test
    void toStringBuffer_ShouldReturnBufferWithSameCharacters_ForNonEmptyArray() {
        // given
        Character[] input = new Character[] { 'J', 'a', 'v', 'a' };
        StringBuffer expected = new StringBuffer("Java");
        // when
        StringBuffer actual = CharacterArrayConversions.toStringBuffer(input, mockConverter);
        // then
        assertEquals(expected.toString(), actual.toString(), "The resulting StringBuffer should contain the same characters as the input array");
        assertEquals(expected.length(), actual.length(), "The length of the resulting StringBuffer should match the input array length");
    }

    @Test
    void toStringBuffer_ShouldReturnEmptyBuffer_ForEmptyArray() {
        // given
        Character[] input = new Character[0];
        StringBuffer expected = new StringBuffer();
        // when
        StringBuffer actual = CharacterArrayConversions.toStringBuffer(input, mockConverter);
        // then
        assertEquals(expected.toString(), actual.toString(), "An empty input array should produce an empty StringBuffer");
        assertEquals(0, actual.length(), "The length of the buffer for an empty array should be zero");
    }

    @Test
    void toStringBuffer_ShouldThrowNullPointerException_WhenInputIsNull() {
        // given
        Object input = null;
        // when / then
        assertThrows(NullPointerException.class, () -> CharacterArrayConversions.toStringBuffer(input, mockConverter), "Passing null as the source object should result in a NullPointerException");
    }

    /* -------------------------------------------------------------
     * Normal conversion group (including empty array and null element)
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "{index} => from={0}, expected={1}")
    @MethodSource("normalConversionProvider")
    void toStringBuffer_NormalConversion(Character[] input, String expected) {
        // when
        StringBuffer actual = CharacterArrayConversions.toStringBuffer(input, mockConverter);
        // then
        assertEquals(expected, actual.toString(), "The buffer content should match the expected string");
        assertEquals(expected.length(), actual.length(), "The buffer length should equal the expected string length");
    }

    /* -------------------------------------------------------------
     * Unicode characters group
     * ------------------------------------------------------------- */
    @Test
    void toStringBuffer_UnicodeCharacters() {
        // given: ['\u0000', '\uFFFF', 'Ω']
        Character[] input = toCharacterArray(new String[] { "\u0000", "\uFFFF", "Ω" });
        String expected = "\u0000\uFFFFΩ";
        // when
        StringBuffer actual = CharacterArrayConversions.toStringBuffer(input, mockConverter);
        // then
        assertEquals(expected, actual.toString(), "Unicode characters must be preserved in the resulting buffer");
    }

    /* -------------------------------------------------------------
     * All null elements group
     * ------------------------------------------------------------- */
    @Test
    void toStringBuffer_AllNullElements() {
        // given: [null, null] -> "nullnull"
        Character[] input = toCharacterArray(new String[] { "null", "null" });
        String expected = "nullnull";
        // when
        StringBuffer actual = CharacterArrayConversions.toStringBuffer(input, mockConverter);
        // then
        assertEquals(expected, actual.toString(), "Each null element should be rendered as the literal string \"null\"");
    }

    /* -------------------------------------------------------------
     * Null source array group
     * ------------------------------------------------------------- */
    @Test
    void toStringBuffer_NullSourceArray_ShouldThrowNPE() {
        // given
        Object input = null;
        // when / then
        assertThrows(NullPointerException.class, () -> CharacterArrayConversions.toStringBuffer(input, mockConverter), "Passing null as the source object must throw NullPointerException");
    }

    /* -------------------------------------------------------------
     * Invalid source type groups (int[] and String[])
     * ------------------------------------------------------------- */
    @Test
    void toStringBuffer_InvalidSourceType_IntArray_ShouldThrowClassCastException() {
        // given: an int[] cast to Object
        Object input = new int[] { 1, 2, 3 };
        // when / then
        assertThrows(ClassCastException.class, () -> CharacterArrayConversions.toStringBuffer(input, mockConverter), "Providing an int[] should result in a ClassCastException");
    }

    @Test
    void toStringBuffer_InvalidSourceType_StringArray_ShouldThrowClassCastException() {
        // given: a String[] cast to Object
        Object input = new String[] { "a", "b", "c" };
        // when / then
        assertThrows(ClassCastException.class, () -> CharacterArrayConversions.toStringBuffer(input, mockConverter), "Providing a String[] should result in a ClassCastException");
    }

    /* -------------------------------------------------------------
     * Large array conversion group (100 'a' characters)
     * ------------------------------------------------------------- */
    @Test
    void toStringBuffer_LargeArrayConversion() {
        // given: 100 'a' characters
        Character[] input = new Character[100];
        for (int i = 0; i < input.length; i++) {
            input[i] = 'a';
        }
        String expected = "a".repeat(100);
        // when
        StringBuffer actual = CharacterArrayConversions.toStringBuffer(input, mockConverter);
        // then
        assertEquals(100, actual.length(), "The buffer length should be 100");
        assertEquals(expected, actual.toString(), "All 100 characters must be correctly appended");
    }

    /* -------------------------------------------------------------
     * Non‑null converter argument group
     * ------------------------------------------------------------- */
    @Test
    void toStringBuffer_NonNullConverterArgument_IgnoredByMethod() {
        // given a distinct mock Converter (different from the field mock)
        Converter anotherMock = mock(Converter.class);
        Character[] input = toCharacterArray(new String[] { "x", "y", "z" });
        String expected = "xyz";
        // when
        StringBuffer actual = CharacterArrayConversions.toStringBuffer(input, anotherMock);
        // then
        assertEquals(expected, actual.toString(), "The converter argument is ignored, so the result must be identical to the normal case");
    }
}
