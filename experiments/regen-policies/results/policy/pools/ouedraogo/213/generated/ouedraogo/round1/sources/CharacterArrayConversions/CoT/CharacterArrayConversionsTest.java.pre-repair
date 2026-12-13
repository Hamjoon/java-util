package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class CharacterArrayConversionsTest {

    /* ----------------------------------------------------------------------
     * Helper – a minimal Converter instance required by the methods under test.
     * The converter argument is not used by the implementation, so any instance
     * is sufficient.
     * ---------------------------------------------------------------------- */
    private static final Converter DUMMY_CONVERTER = new Converter(new ConverterOptions());

    /* ----------------------------------------------------------------------
     * Basic functional tests
     * ---------------------------------------------------------------------- */

    @Test
    public void toString_normalArray_returnsConcatenatedString() {
        Character[] input = new Character[] {'J', 'u', 'n', 'i', 't'};
        String result = CharacterArrayConversions.toString(input, DUMMY_CONVERTER);
        assertEquals("JUnit", result);
    }

    @Test
    public void toStringBuilder_normalArray_returnsMatchingBuilder() {
        Character[] input = new Character[] {'T', 'e', 's', 't'};
        StringBuilder sb = CharacterArrayConversions.toStringBuilder(input, DUMMY_CONVERTER);
        assertEquals("Test", sb.toString());
        // capacity should be at least the length of the array
        assertThat(sb.capacity(), greaterThanOrEqualTo(input.length));
    }

    @Test
    public void toStringBuffer_normalArray_returnsMatchingBuffer() {
        Character[] input = new Character[] {'B', 'u', 'f', 'f', 'e', 'r'};
        StringBuffer buf = CharacterArrayConversions.toStringBuffer(input, DUMMY_CONVERTER);
        assertEquals("Buffer", buf.toString());
        // capacity should be at least the length of the array
        assertThat(buf.capacity(), greaterThanOrEqualTo(input.length));
    }

    /* ----------------------------------------------------------------------
     * Edge‑case tests
     * ---------------------------------------------------------------------- */

    @Test
    public void toString_emptyArray_returnsEmptyString() {
        Character[] input = new Character[0];
        String result = CharacterArrayConversions.toString(input, DUMMY_CONVERTER);
        assertEquals("", result);
    }

    @Test
    public void toStringBuilder_emptyArray_returnsEmptyBuilder() {
        Character[] input = new Character[0];
        StringBuilder sb = CharacterArrayConversions.toStringBuilder(input, DUMMY_CONVERTER);
        assertEquals("", sb.toString());
    }

    @Test
    public void toStringBuffer_emptyArray_returnsEmptyBuffer() {
        Character[] input = new Character[0];
        StringBuffer buf = CharacterArrayConversions.toStringBuffer(input, DUMMY_CONVERTER);
        assertEquals("", buf.toString());
    }

    @Test
    public void toString_arrayWithNullElements_appendsLiteralNull() {
        Character[] input = new Character[] {null, 'A', null, 'B'};
        String result = CharacterArrayConversions.toString(input, DUMMY_CONVERTER);
        // StringBuilder.append(null) appends the string "null"
        assertEquals("nullAnullB", result);
    }

    @Test
    public void toStringBuilder_arrayWithNullElements_appendsLiteralNull() {
        Character[] input = new Character[] {null, 'X'};
        StringBuilder sb = CharacterArrayConversions.toStringBuilder(input, DUMMY_CONVERTER);
        assertEquals("nullX", sb.toString());
    }

    @Test
    public void toStringBuffer_arrayWithNullElements_appendsLiteralNull() {
        Character[] input = new Character[] {'Y', null};
        StringBuffer buf = CharacterArrayConversions.toStringBuffer(input, DUMMY_CONVERTER);
        assertEquals("Ynull", buf.toString());
    }

    @Test(expected = NullPointerException.class)
    public void toString_nullFrom_throwsNPE() {
        CharacterArrayConversions.toString(null, DUMMY_CONVERTER);
    }

    @Test(expected = NullPointerException.class)
    public void toStringBuilder_nullFrom_throwsNPE() {
        CharacterArrayConversions.toStringBuilder(null, DUMMY_CONVERTER);
    }

    @Test(expected = NullPointerException.class)
    public void toStringBuffer_nullFrom_throwsNPE() {
        CharacterArrayConversions.toStringBuffer(null, DUMMY_CONVERTER);
    }

    @Test(expected = ClassCastException.class)
    public void toString_wrongType_throwsClassCastException() {
        // Passing a String[] instead of Character[]
        Object wrong = new String[] {"a", "b"};
        CharacterArrayConversions.toString(wrong, DUMMY_CONVERTER);
    }

    @Test(expected = ClassCastException.class)
    public void toStringBuilder_wrongType_throwsClassCastException() {
        Object wrong = new Integer[] {1, 2};
        CharacterArrayConversions.toStringBuilder(wrong, DUMMY_CONVERTER);
    }

    @Test(expected = ClassCastException.class)
    public void toStringBuffer_wrongType_throwsClassCastException() {
        Object wrong = new Object();
        CharacterArrayConversions.toStringBuffer(wrong, DUMMY_CONVERTER);
    }

    /* ----------------------------------------------------------------------
     * Large‑array test (ensures loops handle bigger inputs)
     * ---------------------------------------------------------------------- */

    @Test
    public void toString_largeArray_correctResult() {
        int size = 10_000;
        Character[] input = new Character[size];
        StringBuilder expected = new StringBuilder(size);
        for (int i = 0; i < size; i++) {
            char ch = (char) ('a' + (i % 26));
            input[i] = ch;
            expected.append(ch);
        }
        String result = CharacterArrayConversions.toString(input, DUMMY_CONVERTER);
        assertEquals(expected.toString(), result);
    }
}
