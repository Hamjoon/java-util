package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class CharacterArrayConversionsTest {

    // -----------------------------------------------------------------
    // Helper to create a Converter – the implementation does not use it,
    // but the API requires a non‑null instance for most tests.
    // -----------------------------------------------------------------
    private static final Converter DUMMY_CONVERTER = new Converter(new ConverterOptions());

    // -----------------------------------------------------------------
    // toString() – normal, empty, null elements, large, wrong type, null from
    // -----------------------------------------------------------------
    @Test
    public void toString_normalArray() {
        Character[] src = new Character[]{'a', 'b', 'c'};
        String result = CharacterArrayConversions.toString(src, DUMMY_CONVERTER);
        assertEquals("abc", result);
    }

    @Test
    public void toString_emptyArray() {
        Character[] src = new Character[0];
        String result = CharacterArrayConversions.toString(src, DUMMY_CONVERTER);
        assertEquals("", result);
    }

    @Test
    public void toString_arrayWithNullElements() {
        Character[] src = new Character[]{'x', null, 'y'};
        String result = CharacterArrayConversions.toString(src, DUMMY_CONVERTER);
        // StringBuilder.append(Character) treats null as the string "null"
        assertEquals("xnully", result);
    }

    @Test
    public void toString_largeArray() {
        int size = 10_000;
        Character[] src = new Character[size];
        for (int i = 0; i < size; i++) {
            src[i] = 'a';
        }
        String result = CharacterArrayConversions.toString(src, DUMMY_CONVERTER);
        assertEquals(size, result.length());
        assertThat(result, everyItem(is('a')));
    }

    @Test
    public void toString_unicodeSurrogatePair() {
        // 😀 = U+1F600 -> surrogate pair \uD83D\uDE00
        Character[] src = new Character[]{'\uD83D', '\uDE00'};
        String result = CharacterArrayConversions.toString(src, DUMMY_CONVERTER);
        assertEquals("\uD83D\uDE00", result);
        assertEquals(2, result.length()); // two char units
    }

    @Test(expected = NullPointerException.class)
    public void toString_nullFrom() {
        CharacterArrayConversions.toString(null, DUMMY_CONVERTER);
    }

    @Test(expected = ClassCastException.class)
    public void toString_wrongSourceType() {
        // Passing a String[] should cause a ClassCastException at the cast line
        Object notCharArray = new String[]{"a", "b"};
        CharacterArrayConversions.toString(notCharArray, DUMMY_CONVERTER);
    }

    @Test
    public void toString_nullConverterIsIgnored() {
        Character[] src = new Character[]{'p', 'q'};
        String result = CharacterArrayConversions.toString(src, null);
        assertEquals("pq", result);
    }

    // -----------------------------------------------------------------
    // toStringBuilder() – same scenarios as toString()
    // -----------------------------------------------------------------
    @Test
    public void toStringBuilder_normalArray() {
        Character[] src = new Character[]{'a', 'b', 'c'};
        StringBuilder sb = CharacterArrayConversions.toStringBuilder(src, DUMMY_CONVERTER);
        assertEquals("abc", sb.toString());
    }

    @Test
    public void toStringBuilder_emptyArray() {
        Character[] src = new Character[0];
        StringBuilder sb = CharacterArrayConversions.toStringBuilder(src, DUMMY_CONVERTER);
        assertEquals(0, sb.length());
    }

    @Test
    public void toStringBuilder_arrayWithNullElements() {
        Character[] src = new Character[]{'x', null, 'y'};
        StringBuilder sb = CharacterArrayConversions.toStringBuilder(src, DUMMY_CONVERTER);
        assertEquals("xnully", sb.toString());
    }

    @Test
    public void toStringBuilder_largeArray() {
        int size = 5_000;
        Character[] src = new Character[size];
        for (int i = 0; i < size; i++) src[i] = 'z';
        StringBuilder sb = CharacterArrayConversions.toStringBuilder(src, DUMMY_CONVERTER);
        assertEquals(size, sb.length());
        assertThat(sb.toString(), everyItem(is('z')));
    }

    @Test(expected = NullPointerException.class)
    public void toStringBuilder_nullFrom() {
        CharacterArrayConversions.toStringBuilder(null, DUMMY_CONVERTER);
    }

    @Test(expected = ClassCastException.class)
    public void toStringBuilder_wrongSourceType() {
        Object notCharArray = new Integer[]{1, 2};
        CharacterArrayConversions.toStringBuilder(notCharArray, DUMMY_CONVERTER);
    }

    @Test
    public void toStringBuilder_nullConverterIsIgnored() {
        Character[] src = new Character[]{'m', 'n'};
        StringBuilder sb = CharacterArrayConversions.toStringBuilder(src, null);
        assertEquals("mn", sb.toString());
    }

    // -----------------------------------------------------------------
    // toStringBuffer() – same scenarios as toString()
    // -----------------------------------------------------------------
    @Test
    public void toStringBuffer_normalArray() {
        Character[] src = new Character[]{'a', 'b', 'c'};
        StringBuffer buf = CharacterArrayConversions.toStringBuffer(src, DUMMY_CONVERTER);
        assertEquals("abc", buf.toString());
    }

    @Test
    public void toStringBuffer_emptyArray() {
        Character[] src = new Character[0];
        StringBuffer buf = CharacterArrayConversions.toStringBuffer(src, DUMMY_CONVERTER);
        assertEquals(0, buf.length());
    }

    @Test
    public void toStringBuffer_arrayWithNullElements() {
        Character[] src = new Character[]{'x', null, 'y'};
        StringBuffer buf = CharacterArrayConversions.toStringBuffer(src, DUMMY_CONVERTER);
        assertEquals("xnully", buf.toString());
    }

    @Test
    public void toStringBuffer_largeArray() {
        int size = 7_000;
        Character[] src = new Character[size];
        for (int i = 0; i < size; i++) src[i] = 'k';
        StringBuffer buf = CharacterArrayConversions.toStringBuffer(src, DUMMY_CONVERTER);
        assertEquals(size, buf.length());
        assertThat(buf.toString(), everyItem(is('k')));
    }

    @Test(expected = NullPointerException.class)
    public void toStringBuffer_nullFrom() {
        CharacterArrayConversions.toStringBuffer(null, DUMMY_CONVERTER);
    }

    @Test(expected = ClassCastException.class)
    public void toStringBuffer_wrongSourceType() {
        Object notCharArray = "not an array";
        CharacterArrayConversions.toStringBuffer(notCharArray, DUMMY_CONVERTER);
    }

    @Test
    public void toStringBuffer_nullConverterIsIgnored() {
        Character[] src = new Character[]{'u', 'v'};
        StringBuffer buf = CharacterArrayConversions.toStringBuffer(src, null);
        assertEquals("uv", buf.toString());
    }
}
