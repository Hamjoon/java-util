package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class CharacterArrayConversionsTest {

    // Helper to obtain a dummy Converter instance (the converter is not used by the methods under test)
    private static Converter dummyConverter() {
        return new Converter(new ConverterOptions());
    }

    /* -------------------------------------------------
     * Tests for CharacterArrayConversions.toString(...)
     * ------------------------------------------------- */

    @Test
    public void testToStringTypical() {
        Character[] input = new Character[] { 'J', 'u', 'n', 'i', 't' };
        String result = CharacterArrayConversions.toString(input, dummyConverter());
        assertEquals("JUnit", result);
    }

    @Test
    public void testToStringEmptyArray() {
        Character[] input = new Character[0];
        String result = CharacterArrayConversions.toString(input, dummyConverter());
        assertEquals("", result);
    }

    @Test
    public void testToStringArrayWithNullElements() {
        Character[] input = new Character[] { 'A', null, 'B' };
        // According to StringBuilder.append(Object), null is appended as "null"
        String result = CharacterArrayConversions.toString(input, dummyConverter());
        assertEquals("AnullB", result);
    }

    @Test
    public void testToStringInvalidSourceTypeThrowsClassCastException() {
        Object notACharArray = new String[] { "a", "b" };
        try {
            CharacterArrayConversions.toString(notACharArray, dummyConverter());
            fail("Expected ClassCastException");
        } catch (ClassCastException e) {
            // expected
        }
    }

    @Test
    public void testToStringNullInputThrowsNullPointerException() {
        try {
            CharacterArrayConversions.toString(null, dummyConverter());
            fail("Expected NullPointerException");
        } catch (NullPointerException e) {
            // expected
        }
    }

    /* -------------------------------------------------
     * Tests for CharacterArrayConversions.toStringBuilder(...)
     * ------------------------------------------------- */

    @Test
    public void testToStringBuilderTypical() {
        Character[] input = new Character[] { 'H', 'e', 'l', 'l', 'o' };
        StringBuilder sb = CharacterArrayConversions.toStringBuilder(input, dummyConverter());
        assertEquals("Hello", sb.toString());
    }

    @Test
    public void testToStringBuilderEmptyArray() {
        Character[] input = new Character[0];
        StringBuilder sb = CharacterArrayConversions.toStringBuilder(input, dummyConverter());
        assertEquals(0, sb.length());
        assertEquals("", sb.toString());
    }

    @Test
    public void testToStringBuilderArrayWithNullElements() {
        Character[] input = new Character[] { null, 'X', null };
        StringBuilder sb = CharacterArrayConversions.toStringBuilder(input, dummyConverter());
        // null elements become the string "null"
        assertEquals("nullXnull", sb.toString());
    }

    @Test
    public void testToStringBuilderInvalidSourceTypeThrowsClassCastException() {
        Object notACharArray = new int[] { 1, 2, 3 };
        try {
            CharacterArrayConversions.toStringBuilder(notACharArray, dummyConverter());
            fail("Expected ClassCastException");
        } catch (ClassCastException e) {
            // expected
        }
    }

    @Test
    public void testToStringBuilderNullInputThrowsNullPointerException() {
        try {
            CharacterArrayConversions.toStringBuilder(null, dummyConverter());
            fail("Expected NullPointerException");
        } catch (NullPointerException e) {
            // expected
        }
    }

    /* -------------------------------------------------
     * Tests for CharacterArrayConversions.toStringBuffer(...)
     * ------------------------------------------------- */

    @Test
    public void testToStringBufferTypical() {
        Character[] input = new Character[] { 'B', 'u', 'f', 'f', 'e', 'r' };
        StringBuffer sb = CharacterArrayConversions.toStringBuffer(input, dummyConverter());
        assertEquals("Buffer", sb.toString());
    }

    @Test
    public void testToStringBufferEmptyArray() {
        Character[] input = new Character[0];
        StringBuffer sb = CharacterArrayConversions.toStringBuffer(input, dummyConverter());
        assertEquals(0, sb.length());
        assertEquals("", sb.toString());
    }

    @Test
    public void testToStringBufferArrayWithNullElements() {
        Character[] input = new Character[] { 'Y', null };
        StringBuffer sb = CharacterArrayConversions.toStringBuffer(input, dummyConverter());
        assertEquals("Ynull", sb.toString());
    }

    @Test
    public void testToStringBufferInvalidSourceTypeThrowsClassCastException() {
        Object notACharArray = "Not an array";
        try {
            CharacterArrayConversions.toStringBuffer(notACharArray, dummyConverter());
            fail("Expected ClassCastException");
        } catch (ClassCastException e) {
            // expected
        }
    }

    @Test
    public void testToStringBufferNullInputThrowsNullPointerException() {
        try {
            CharacterArrayConversions.toStringBuffer(null, dummyConverter());
            fail("Expected NullPointerException");
        } catch (NullPointerException e) {
            // expected
        }
    }

    /* -------------------------------------------------
     * Additional sanity check: the converter argument is ignored
     * ------------------------------------------------- */

    @Test
    public void testMethodsIgnoreConverterInstance() {
        Character[] input = new Character[] { 'I', 'g', 'n', 'o', 'r', 'e' };
        Converter converter1 = new Converter(new ConverterOptions());
        Converter converter2 = new Converter(new ConverterOptions()); // distinct instance

        String s1 = CharacterArrayConversions.toString(input, converter1);
        String s2 = CharacterArrayConversions.toString(input, converter2);
        assertEquals(s1, s2);

        StringBuilder sb1 = CharacterArrayConversions.toStringBuilder(input, converter1);
        StringBuilder sb2 = CharacterArrayConversions.toStringBuilder(input, converter2);
        assertEquals(sb1.toString(), sb2.toString());

        StringBuffer buf1 = CharacterArrayConversions.toStringBuffer(input, converter1);
        StringBuffer buf2 = CharacterArrayConversions.toStringBuffer(input, converter2);
        assertEquals(buf1.toString(), buf2.toString());
    }
}
