package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharacterArrayConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class CharacterArrayConversionsTest {

    // Helper method to obtain a dummy Converter instance (the conversion methods ignore it)
    private static Converter dummyConverter() {
        return new Converter(new ConverterOptions());
    }

    @Test
    public void testToString_WithTypicalCharacters() {
        Character[] input = new Character[] {'J', 'a', 'v', 'a'};
        String result = CharacterArrayConversions.toString(input, dummyConverter());
        assertEquals("Java", result);
    }

    @Test
    public void testToString_WithEmptyArray() {
        Character[] input = new Character[0];
        String result = CharacterArrayConversions.toString(input, dummyConverter());
        assertEquals("", result);
    }

    @Test(expected = NullPointerException.class)
    public void testToString_WithNullElementThrowsNPE() {
        Character[] input = new Character[] {'A', null, 'Z'};
        // The method will try to unbox the null Character, causing NPE.
        CharacterArrayConversions.toString(input, dummyConverter());
    }

    @Test(expected = ClassCastException.class)
    public void testToString_WithWrongArrayTypeThrowsClassCastException() {
        // Intentionally pass an Integer[]; the internal cast to Character[] should fail.
        Object wrong = new Integer[] {1, 2, 3};
        CharacterArrayConversions.toString(wrong, dummyConverter());
    }

    @Test(expected = NullPointerException.class)
    public void testToString_WithNullArrayReferenceThrowsNPE() {
        CharacterArrayConversions.toString(null, dummyConverter());
    }

    @Test
    public void testToStringBuilder_ReturnsCorrectContent() {
        Character[] input = new Character[] {'t', 'e', 's', 't'};
        StringBuilder sb = CharacterArrayConversions.toStringBuilder(input, dummyConverter());
        assertNotNull(sb);
        assertThat(sb, instanceOf(StringBuilder.class));
        assertEquals("test", sb.toString());

        // Verify that the returned StringBuilder is mutable and independent.
        sb.append('s');
        assertEquals("tests", sb.toString());
    }

    @Test
    public void testToStringBuilder_WithEmptyArray() {
        Character[] input = new Character[0];
        StringBuilder sb = CharacterArrayConversions.toStringBuilder(input, dummyConverter());
        assertEquals("", sb.toString());
    }

    @Test(expected = NullPointerException.class)
    public void testToStringBuilder_WithNullElementThrowsNPE() {
        Character[] input = new Character[] {'x', null, 'y'};
        CharacterArrayConversions.toStringBuilder(input, dummyConverter());
    }

    @Test
    public void testToStringBuffer_ReturnsCorrectContent() {
        Character[] input = new Character[] {'b', 'u', 'f', 'f', 'e', 'r'};
        StringBuffer buf = CharacterArrayConversions.toStringBuffer(input, dummyConverter());
        assertNotNull(buf);
        assertThat(buf, instanceOf(StringBuffer.class));
        assertEquals("buffer", buf.toString());

        // Verify mutability.
        buf.append('!');
        assertEquals("buffer!", buf.toString());
    }

    @Test
    public void testToStringBuffer_WithEmptyArray() {
        Character[] input = new Character[0];
        StringBuffer buf = CharacterArrayConversions.toStringBuffer(input, dummyConverter());
        assertEquals("", buf.toString());
    }

    @Test(expected = NullPointerException.class)
    public void testToStringBuffer_WithNullElementThrowsNPE() {
        Character[] input = new Character[] {null};
        CharacterArrayConversions.toStringBuffer(input, dummyConverter());
    }

    @Test(expected = NullPointerException.class)
    public void testToStringBuffer_WithNullArrayReferenceThrowsNPE() {
        CharacterArrayConversions.toStringBuffer(null, dummyConverter());
    }

    @Test
    public void testMethodsIgnoreConverterArgument() {
        Character[] input = new Character[] {'i', 'g', 'n', 'o', 'r', 'e'};
        // Pass a null converter – the implementation does not dereference it.
        String s = CharacterArrayConversions.toString(input, null);
        assertEquals("ignore", s);

        StringBuilder sb = CharacterArrayConversions.toStringBuilder(input, null);
        assertEquals("ignore", sb.toString());

        StringBuffer buf = CharacterArrayConversions.toStringBuffer(input, null);
        assertEquals("ignore", buf.toString());
    }
}
