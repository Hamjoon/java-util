package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class CharacterArrayConversionsTest {

    /** Helper to create a simple Converter instance – the converter is not used by the
     *  methods under test, but a non‑null instance satisfies the method signature. */
    private static Converter createConverter() {
        return new Converter(new ConverterOptions());
    }

    // ----------------------------------------------------------------------
    //  List of public (package‑private) static methods in CharacterArrayConversions
    // ----------------------------------------------------------------------
    // 1. static String toString(Object from, Converter converter)
    // 2. static StringBuilder toStringBuilder(Object from, Converter converter)
    // 3. static StringBuffer toStringBuffer(Object from, Converter converter)

    // ----------------------------------------------------------------------
    //  Basic functionality tests
    // ----------------------------------------------------------------------
    @Test
    public void testToString_basic() {
        Character[] chars = new Character[] { 'J', 'a', 'v', 'a' };
        String result = CharacterArrayConversions.toString(chars, createConverter());
        assertEquals("Java", result);
    }

    @Test
    public void testToStringBuilder_basic() {
        Character[] chars = new Character[] { 'T', 'e', 's', 't' };
        StringBuilder sb = CharacterArrayConversions.toStringBuilder(chars, createConverter());
        assertNotNull(sb);
        assertEquals("Test", sb.toString());
        // also verify the capacity matches the length of the input array
        assertThat(sb.capacity(), greaterThanOrEqualTo(chars.length));
    }

    @Test
    public void testToStringBuffer_basic() {
        Character[] chars = new Character[] { 'B', 'u', 'f', 'f', 'e', 'r' };
        StringBuffer buf = CharacterArrayConversions.toStringBuffer(chars, createConverter());
        assertNotNull(buf);
        assertEquals("Buffer", buf.toString());
        // capacity should be at least the array length
        assertThat(buf.capacity(), greaterThanOrEqualTo(chars.length));
    }

    // ----------------------------------------------------------------------
    //  Edge case tests
    // ----------------------------------------------------------------------
    @Test
    public void testToString_emptyArray() {
        Character[] empty = new Character[0];
        String result = CharacterArrayConversions.toString(empty, createConverter());
        assertEquals("", result);
    }

    @Test
    public void testToStringBuilder_emptyArray() {
        Character[] empty = new Character[0];
        StringBuilder sb = CharacterArrayConversions.toStringBuilder(empty, createConverter());
        assertEquals(0, sb.length());
        assertEquals("", sb.toString());
    }

    @Test
    public void testToStringBuffer_emptyArray() {
        Character[] empty = new Character[0];
        StringBuffer buf = CharacterArrayConversions.toStringBuffer(empty, createConverter());
        assertEquals(0, buf.length());
        assertEquals("", buf.toString());
    }

    @Test(expected = NullPointerException.class)
    public void testToString_nullFromArgument() {
        // The method casts the argument to Character[]; a null value triggers NPE
        CharacterArrayConversions.toString(null, createConverter());
    }

    @Test(expected = NullPointerException.class)
    public void testToStringBuilder_nullFromArgument() {
        CharacterArrayConversions.toStringBuilder(null, createConverter());
    }

    @Test(expected = NullPointerException.class)
    public void testToStringBuffer_nullFromArgument() {
        CharacterArrayConversions.toStringBuffer(null, createConverter());
    }

    @Test(expected = NullPointerException.class)
    public void testToString_arrayWithNullElement() {
        Character[] chars = new Character[] { 'A', null, 'C' };
        // The loop will attempt to append a null Character, causing NPE via autounboxing
        CharacterArrayConversions.toString(chars, createConverter());
    }

    @Test(expected = NullPointerException.class)
    public void testToStringBuilder_arrayWithNullElement() {
        Character[] chars = new Character[] { null };
        CharacterArrayConversions.toStringBuilder(chars, createConverter());
    }

    @Test(expected = NullPointerException.class)
    public void testToStringBuffer_arrayWithNullElement() {
        Character[] chars = new Character[] { 'X', null };
        CharacterArrayConversions.toStringBuffer(chars, createConverter());
    }

    @Test
    public void testMethodsIgnoreConverterParameter() {
        // Pass a null converter – the implementation does not use it, so no NPE should be thrown
        Character[] chars = new Character[] { 'N', 'U', 'L', 'L' };
        assertEquals("NULL", CharacterArrayConversions.toString(chars, null));
        assertEquals("NULL", CharacterArrayConversions.toStringBuilder(chars, null).toString());
        assertEquals("NULL", CharacterArrayConversions.toStringBuffer(chars, null).toString());
    }

    @Test
    public void testLargeArrayPerformance() {
        // Build a relatively large Character array (e.g., 10,000 elements) and ensure conversion succeeds
        int size = 10_000;
        Character[] large = new Character[size];
        for (int i = 0; i < size; i++) {
            large[i] = (char) ('a' + (i % 26));
        }
        String result = CharacterArrayConversions.toString(large, createConverter());
        assertEquals(size, result.length());
        // Verify first and last characters to be sure ordering is preserved
        assertEquals('a', result.charAt(0));
        assertEquals((char) ('a' + ((size - 1) % 26)), result.charAt(size - 1));
    }
}
