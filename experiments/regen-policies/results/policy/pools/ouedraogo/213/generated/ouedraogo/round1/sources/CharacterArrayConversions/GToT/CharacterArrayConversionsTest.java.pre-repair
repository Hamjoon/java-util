package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class CharacterArrayConversionsTest {

    /* --------------------------------------------------------------
     * Helper – a minimal Converter instance (the methods under test do
     * not actually use the Converter, but the signature requires it).
     * -------------------------------------------------------------- */
    private static final Converter DUMMY_CONVERTER = new Converter(new ConverterOptions());

    /* --------------------------------------------------------------
     * ----------  toString()  ---------------------------------------
     * -------------------------------------------------------------- */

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
        // null is appended as the literal "null"
        assertEquals("xnully", result);
    }

    @Test(expected = NullPointerException.class)
    public void toString_nullSourceThrowsNPE() {
        CharacterArrayConversions.toString(null, DUMMY_CONVERTER);
    }

    @Test(expected = ClassCastException.class)
    public void toString_wrongSourceTypeThrowsCCE() {
        String[] wrong = new String[]{"a", "b"};
        CharacterArrayConversions.toString(wrong, DUMMY_CONVERTER);
    }

    @Test
    public void toString_nullConverterIsAccepted() {
        Character[] src = new Character[]{'p', 'q'};
        String result = CharacterArrayConversions.toString(src, null);
        assertEquals("pq", result);
    }

    /* --------------------------------------------------------------
     * ----------  toStringBuilder()  --------------------------------
     * -------------------------------------------------------------- */

    @Test
    public void toStringBuilder_normalArray() {
        Character[] src = new Character[]{'h', 'i'};
        StringBuilder sb = CharacterArrayConversions.toStringBuilder(src, DUMMY_CONVERTER);
        assertNotNull(sb);
        assertEquals("hi", sb.toString());
    }

    @Test
    public void toStringBuilder_emptyArray() {
        Character[] src = new Character[0];
        StringBuilder sb = CharacterArrayConversions.toStringBuilder(src, DUMMY_CONVERTER);
        assertEquals(0, sb.length());
    }

    @Test
    public void toStringBuilder_arrayWithNullElements() {
        Character[] src = new Character[]{null, 'z'};
        StringBuilder sb = CharacterArrayConversions.toStringBuilder(src, DUMMY_CONVERTER);
        assertEquals("nullz", sb.toString());
    }

    @Test(expected = NullPointerException.class)
    public void toStringBuilder_nullSourceThrowsNPE() {
        CharacterArrayConversions.toStringBuilder(null, DUMMY_CONVERTER);
    }

    @Test(expected = ClassCastException.class)
    public void toStringBuilder_wrongSourceTypeThrowsCCE() {
        Integer[] wrong = new Integer[]{1, 2};
        CharacterArrayConversions.toStringBuilder(wrong, DUMMY_CONVERTER);
    }

    @Test
    public void toStringBuilder_nullConverterIsAccepted() {
        Character[] src = new Character[]{'m'};
        StringBuilder sb = CharacterArrayConversions.toStringBuilder(src, null);
        assertEquals("m", sb.toString());
    }

    /* --------------------------------------------------------------
     * ----------  toStringBuffer()  ---------------------------------
     * -------------------------------------------------------------- */

    @Test
    public void toStringBuffer_normalArray() {
        Character[] src = new Character[]{'1', '2', '3'};
        StringBuffer sb = CharacterArrayConversions.toStringBuffer(src, DUMMY_CONVERTER);
        assertNotNull(sb);
        assertEquals("123", sb.toString());
    }

    @Test
    public void toStringBuffer_emptyArray() {
        Character[] src = new Character[0];
        StringBuffer sb = CharacterArrayConversions.toStringBuffer(src, DUMMY_CONVERTER);
        assertEquals(0, sb.length());
    }

    @Test
    public void toStringBuffer_arrayWithNullElements() {
        Character[] src = new Character[]{null, null};
        StringBuffer sb = CharacterArrayConversions.toStringBuffer(src, DUMMY_CONVERTER);
        // Each null becomes the literal "null"
        assertEquals("nullnull", sb.toString());
    }

    @Test(expected = NullPointerException.class)
    public void toStringBuffer_nullSourceThrowsNPE() {
        CharacterArrayConversions.toStringBuffer(null, DUMMY_CONVERTER);
    }

    @Test(expected = ClassCastException.class)
    public void toStringBuffer_wrongSourceTypeThrowsCCE() {
        Boolean[] wrong = new Boolean[]{true, false};
        CharacterArrayConversions.toStringBuffer(wrong, DUMMY_CONVERTER);
    }

    @Test
    public void toStringBuffer_nullConverterIsAccepted() {
        Character[] src = new Character[]{'a'};
        StringBuffer sb = CharacterArrayConversions.toStringBuffer(src, null);
        assertEquals("a", sb.toString());
    }
}
