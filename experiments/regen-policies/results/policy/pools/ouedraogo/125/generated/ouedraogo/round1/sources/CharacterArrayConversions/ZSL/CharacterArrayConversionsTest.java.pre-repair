package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharacterArrayConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;

import static org.junit.Assert.*;

public class CharacterArrayConversionsTest {

    // Helper to create a dummy Converter – the methods under test ignore this argument
    private static Converter dummyConverter() {
        return new Converter(new ConverterOptions());
    }

    @Test
    public void testToStringWithTypicalCharacters() {
        Character[] input = new Character[] { 'h', 'e', 'l', 'l', 'o' };
        String result = CharacterArrayConversions.toString(input, dummyConverter());
        assertEquals("hello", result);
    }

    @Test
    public void testToStringWithEmptyArray() {
        Character[] input = new Character[0];
        String result = CharacterArrayConversions.toString(input, dummyConverter());
        assertEquals("", result);
    }

    @Test(expected = NullPointerException.class)
    public void testToStringWithNullArray() {
        CharacterArrayConversions.toString(null, dummyConverter());
    }

    @Test(expected = NullPointerException.class)
    public void testToStringWithNullElement() {
        Character[] input = new Character[] { 'a', null, 'c' };
        // The null element will be unboxed when appended, causing NPE
        CharacterArrayConversions.toString(input, dummyConverter());
    }

    @Test
    public void testToStringBuilderContentAndMutability() {
        Character[] input = new Character[] { 'J', 'U', 'N', 'I', 'T' };
        StringBuilder sb = CharacterArrayConversions.toStringBuilder(input, dummyConverter());
        // Verify initial content
        assertEquals("JUNIT", sb.toString());

        // Verify that the returned builder is mutable and independent
        sb.append("-Test");
        assertEquals("JUNIT-Test", sb.toString());
    }

    @Test
    public void testToStringBuilderWithEmptyArray() {
        Character[] input = new Character[0];
        StringBuilder sb = CharacterArrayConversions.toStringBuilder(input, dummyConverter());
        assertEquals(0, sb.length());
        assertEquals("", sb.toString());
    }

    @Test(expected = NullPointerException.class)
    public void testToStringBuilderWithNullArray() {
        CharacterArrayConversions.toStringBuilder(null, dummyConverter());
    }

    @Test(expected = NullPointerException.class)
    public void testToStringBuilderWithNullElement() {
        Character[] input = new Character[] { 'x', null };
        CharacterArrayConversions.toStringBuilder(input, dummyConverter());
    }

    @Test
    public void testToStringBufferContentAndMutability() {
        Character[] input = new Character[] { 'B', 'u', 'f', 'f', 'e', 'r' };
        StringBuffer sbuf = CharacterArrayConversions.toStringBuffer(input, dummyConverter());
        assertEquals("Buffer", sbuf.toString());

        // Mutate the buffer and verify changes
        sbuf.append("-123");
        assertEquals("Buffer-123", sbuf.toString());
    }

    @Test
    public void testToStringBufferWithEmptyArray() {
        Character[] input = new Character[0];
        StringBuffer sbuf = CharacterArrayConversions.toStringBuffer(input, dummyConverter());
        assertEquals(0, sbuf.length());
        assertEquals("", sbuf.toString());
    }

    @Test(expected = NullPointerException.class)
    public void testToStringBufferWithNullArray() {
        CharacterArrayConversions.toStringBuffer(null, dummyConverter());
    }

    @Test(expected = NullPointerException.class)
    public void testToStringBufferWithNullElement() {
        Character[] input = new Character[] { null };
        CharacterArrayConversions.toStringBuffer(input, dummyConverter());
    }

    @Test
    public void testUnicodeCharacters() {
        Character[] input = new Character[] { '\u00A9', '\u03A9', '\uD83D', '\uDE00' }; // ©, Ω, 😀 surrogate pair start/end
        String result = CharacterArrayConversions.toString(input, dummyConverter());
        // The surrogate pair will be treated as two separate characters, resulting in a malformed string,
        // but the test ensures that the method does not throw and concatenates the chars as given.
        assertEquals("\u00A9\u03A9\uD83D\uDE00", result);
    }
}
