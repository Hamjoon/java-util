package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharacterArrayConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;

import static org.junit.Assert.*;

public class CharacterArrayConversionsTest {

    /**
     * Helper that creates a Character array from a simple String.
     */
    private static Character[] charsFrom(String s) {
        Character[] result = new Character[s.length()];
        for (int i = 0; i < s.length(); i++) {
            result[i] = s.charAt(i);
        }
        return result;
    }

    /* -------------------------------------------------------
     *  Tests for toString(Object, Converter)
     * ------------------------------------------------------- */

    @Test
    public void toString_WithNormalCharacters_ReturnsConcatenatedString() {
        Character[] source = charsFrom("abcXYZ");
        String result = CharacterArrayConversions.toString(source, null);
        assertEquals("abcXYZ", result);
    }

    @Test
    public void toString_WithEmptyArray_ReturnsEmptyString() {
        Character[] source = new Character[0];
        String result = CharacterArrayConversions.toString(source, null);
        assertEquals("", result);
    }

    @Test(expected = NullPointerException.class)
    public void toString_WithNullElement_ThrowsNullPointerException() {
        Character[] source = new Character[] { 'a', null, 'b' };
        // The method will try to append the null Character, causing NPE.
        CharacterArrayConversions.toString(source, null);
    }

    @Test(expected = ClassCastException.class)
    public void toString_WithWrongArrayType_ThrowsClassCastException() {
        // Pass an array that is not a Character[]; the cast inside the method fails.
        Object notCharArray = new String[] { "a", "b" };
        CharacterArrayConversions.toString(notCharArray, null);
    }

    /* -------------------------------------------------------
     *  Tests for toStringBuilder(Object, Converter)
     * ------------------------------------------------------- */

    @Test
    public void toStringBuilder_WithNormalCharacters_ReturnsBuilderWithSameContent() {
        Character[] source = charsFrom("hello");
        StringBuilder sb = CharacterArrayConversions.toStringBuilder(source, null);
        assertNotNull(sb);
        assertEquals("hello", sb.toString());
        // Verify that the returned object is indeed a StringBuilder
        assertTrue(sb instanceof StringBuilder);
    }

    @Test
    public void toStringBuilder_WithEmptyArray_ReturnsEmptyBuilder() {
        Character[] source = new Character[0];
        StringBuilder sb = CharacterArrayConversions.toStringBuilder(source, null);
        assertNotNull(sb);
        assertEquals(0, sb.length());
    }

    @Test(expected = NullPointerException.class)
    public void toStringBuilder_WithNullElement_ThrowsNullPointerException() {
        Character[] source = new Character[] { 'x', null };
        CharacterArrayConversions.toStringBuilder(source, null);
    }

    @Test(expected = ClassCastException.class)
    public void toStringBuilder_WithWrongArrayType_ThrowsClassCastException() {
        Object notCharArray = new Integer[] { 1, 2 };
        CharacterArrayConversions.toStringBuilder(notCharArray, null);
    }

    /* -------------------------------------------------------
     *  Tests for toStringBuffer(Object, Converter)
     * ------------------------------------------------------- */

    @Test
    public void toStringBuffer_WithNormalCharacters_ReturnsBufferWithSameContent() {
        Character[] source = charsFrom("buffer");
        StringBuffer buf = CharacterArrayConversions.toStringBuffer(source, null);
        assertNotNull(buf);
        assertEquals("buffer", buf.toString());
        // Verify that the returned object is indeed a StringBuffer
        assertTrue(buf instanceof StringBuffer);
    }

    @Test
    public void toStringBuffer_WithEmptyArray_ReturnsEmptyBuffer() {
        Character[] source = new Character[0];
        StringBuffer buf = CharacterArrayConversions.toStringBuffer(source, null);
        assertNotNull(buf);
        assertEquals(0, buf.length());
    }

    @Test(expected = NullPointerException.class)
    public void toStringBuffer_WithNullElement_ThrowsNullPointerException() {
        Character[] source = new Character[] { null };
        CharacterArrayConversions.toStringBuffer(source, null);
    }

    @Test(expected = ClassCastException.class)
    public void toStringBuffer_WithWrongArrayType_ThrowsClassCastException() {
        Object notCharArray = new Object();
        CharacterArrayConversions.toStringBuffer(notCharArray, null);
    }

    /* -------------------------------------------------------
     *  Additional sanity checks – passing a real Converter instance.
     * ------------------------------------------------------- */

    @Test
    public void allMethods_WorkWhenAValidConverterIsProvided() {
        // Even though the Converter is not used internally, we verify that a non‑null instance does not break anything.
        Converter dummy = new Converter(new ConverterOptions());

        Character[] source = charsFrom("mix");
        assertEquals("mix", CharacterArrayConversions.toString(source, dummy));
        assertEquals("mix", CharacterArrayConversions.toStringBuilder(source, dummy).toString());
        assertEquals("mix", CharacterArrayConversions.toStringBuffer(source, dummy).toString());
    }
}
