package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharacterArrayConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;

import static org.junit.Assert.*;

public class CharacterArrayConversionsTest {

    // Helper to create a minimal Converter instance – the methods under test do not use it.
    private static Converter createDummyConverter() {
        return new Converter(new ConverterOptions());
    }

    @Test
    public void testToString_WithTypicalCharacters() {
        Character[] input = new Character[]{'H', 'e', 'l', 'l', 'o'};
        String result = CharacterArrayConversions.toString(input, createDummyConverter());
        assertEquals("Hello", result);
    }

    @Test
    public void testToString_WithEmptyArray() {
        Character[] input = new Character[0];
        String result = CharacterArrayConversions.toString(input, createDummyConverter());
        assertEquals("", result);
    }

    @Test(expected = NullPointerException.class)
    public void testToString_NullInputThrowsNPE() {
        // The method casts the Object to Character[] without a null‑check, so a NPE is expected.
        CharacterArrayConversions.toString(null, createDummyConverter());
    }

    @Test
    public void testToString_WithNullElements() {
        // When a null Character is appended, StringBuilder appends the string "null".
        Character[] input = new Character[]{'a', null, 'b'};
        String result = CharacterArrayConversions.toString(input, createDummyConverter());
        assertEquals("anullb", result);
    }

    @Test
    public void testToString_WithUnicodeCharacters() {
        Character[] input = new Character[]{'\u00A9', '\u20AC', '\uD83D', '\uDE00'}; // ©, €, surrogate pair for 😀
        String result = CharacterArrayConversions.toString(input, createDummyConverter());
        // The surrogate pair should be treated as two separate chars, producing the correct string.
        assertEquals("\u00A9\u20AC\uD83D\uDE00", result);
    }

    @Test
    public void testToStringBuilder_ReturnsCorrectContent() {
        Character[] input = new Character[]{'J', 'U', 'N', 'I', 'T'};
        StringBuilder sb = CharacterArrayConversions.toStringBuilder(input, createDummyConverter());
        assertEquals("JUNIT", sb.toString());

        // Ensure the builder is independent – modifying it does not affect the original array.
        sb.append("X");
        assertEquals("JUNITX", sb.toString());
        assertArrayEquals(new Character[]{'J', 'U', 'N', 'I', 'T'}, input);
    }

    @Test
    public void testToStringBuilder_WithEmptyArray() {
        Character[] input = new Character[0];
        StringBuilder sb = CharacterArrayConversions.toStringBuilder(input, createDummyConverter());
        assertEquals(0, sb.length());
        assertEquals("", sb.toString());
    }

    @Test(expected = NullPointerException.class)
    public void testToStringBuilder_NullInputThrowsNPE() {
        CharacterArrayConversions.toStringBuilder(null, createDummyConverter());
    }

    @Test
    public void testToStringBuffer_ReturnsCorrectContent() {
        Character[] input = new Character[]{'B', 'u', 'f', 'f', 'e', 'r'};
        StringBuffer buffer = CharacterArrayConversions.toStringBuffer(input, createDummyConverter());
        assertEquals("Buffer", buffer.toString());

        // Mutate the buffer and verify it does not affect the source array.
        buffer.append("Test");
        assertEquals("BufferTest", buffer.toString());
        assertArrayEquals(new Character[]{'B', 'u', 'f', 'f', 'e', 'r'}, input);
    }

    @Test
    public void testToStringBuffer_WithNullElements() {
        Character[] input = new Character[]{null, 'X', null};
        StringBuffer buffer = CharacterArrayConversions.toStringBuffer(input, createDummyConverter());
        // Null elements become the string "null".
        assertEquals("nullXnull", buffer.toString());
    }

    @Test
    public void testToStringBuffer_WithEmptyArray() {
        Character[] input = new Character[0];
        StringBuffer buffer = CharacterArrayConversions.toStringBuffer(input, createDummyConverter());
        assertEquals("", buffer.toString());
        assertEquals(0, buffer.length());
    }

    @Test(expected = NullPointerException.class)
    public void testToStringBuffer_NullInputThrowsNPE() {
        CharacterArrayConversions.toStringBuffer(null, createDummyConverter());
    }
}
