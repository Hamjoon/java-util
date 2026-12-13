package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharacterArrayConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;

import static org.junit.Assert.*;

public class CharacterArrayConversionsTest {

    /*** Helper to obtain a dummy Converter – the methods under test never use it ***/
    private static Converter dummyConverter() {
        return new Converter(new ConverterOptions());
    }

    /* ---------------------------------------------------------------------- */
    /*  1. Basic / typical functionality tests                                 */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testToString_TypicalArray() {
        Character[] input = new Character[]{'J', 'u', 'n', 'i', 't'};
        String result = CharacterArrayConversions.toString(input, dummyConverter());
        assertEquals("JUnit", result);
    }

    @Test
    public void testToStringBuilder_TypicalArray() {
        Character[] input = new Character[]{'T', 'e', 's', 't'};
        StringBuilder sb = CharacterArrayConversions.toStringBuilder(input, dummyConverter());
        assertNotNull(sb);
        assertEquals("Test", sb.toString());
    }

    @Test
    public void testToStringBuffer_TypicalArray() {
        Character[] input = new Character[]{'B', 'u', 'f', 'f', 'e', 'r'};
        StringBuffer sbf = CharacterArrayConversions.toStringBuffer(input, dummyConverter());
        assertNotNull(sbf);
        assertEquals("Buffer", sbf.toString());
    }

    /* ---------------------------------------------------------------------- */
    /*  2. Edge‑case tests                                                    */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testToString_EmptyArray() {
        Character[] input = new Character[0];
        String result = CharacterArrayConversions.toString(input, dummyConverter());
        assertEquals("", result);
    }

    @Test
    public void testToStringBuilder_EmptyArray() {
        Character[] input = new Character[0];
        StringBuilder sb = CharacterArrayConversions.toStringBuilder(input, dummyConverter());
        assertNotNull(sb);
        assertEquals(0, sb.length());
    }

    @Test
    public void testToStringBuffer_EmptyArray() {
        Character[] input = new Character[0];
        StringBuffer sbf = CharacterArrayConversions.toStringBuffer(input, dummyConverter());
        assertNotNull(sbf);
        assertEquals(0, sbf.length());
    }

    @Test
    public void testToString_ArrayWithNullElements() {
        Character[] input = new Character[]{'A', null, 'C'};
        // StringBuilder.append(Object) converts null to the literal "null"
        String result = CharacterArrayConversions.toString(input, dummyConverter());
        assertEquals("AnullC", result);
    }

    @Test
    public void testToStringBuilder_ArrayWithNullElements() {
        Character[] input = new Character[]{null, 'X', null};
        StringBuilder sb = CharacterArrayConversions.toStringBuilder(input, dummyConverter());
        assertEquals("nullXnull", sb.toString());
    }

    @Test
    public void testToStringBuffer_ArrayWithNullElements() {
        Character[] input = new Character[]{'1', null, '2'};
        StringBuffer sbf = CharacterArrayConversions.toStringBuffer(input, dummyConverter());
        assertEquals("1null2", sbf.toString());
    }

    @Test
    public void testToString_UnicodeCharacters() {
        Character[] input = new Character[]{'\u00A9', '\u20AC', '\uD83D'}; // ©, €, high surrogate
        String result = CharacterArrayConversions.toString(input, dummyConverter());
        assertEquals("\u00A9\u20AC\uD83D", result);
    }

    /* ---------------------------------------------------------------------- */
    /*  3. Exception / error handling tests                                   */
    /* ---------------------------------------------------------------------- */

    @Test(expected = NullPointerException.class)
    public void testToString_NullArrayReference() {
        CharacterArrayConversions.toString(null, dummyConverter());
    }

    @Test(expected = NullPointerException.class)
    public void testToStringBuilder_NullArrayReference() {
        CharacterArrayConversions.toStringBuilder(null, dummyConverter());
    }

    @Test(expected = NullPointerException.class)
    public void testToStringBuffer_NullArrayReference() {
        CharacterArrayConversions.toStringBuffer(null, dummyConverter());
    }

    @Test(expected = ClassCastException.class)
    public void testToString_WrongArrayType() {
        // Passing a String[] should cause a ClassCastException at the cast site
        Object wrong = new String[]{"a", "b"};
        CharacterArrayConversions.toString(wrong, dummyConverter());
    }

    @Test(expected = ClassCastException.class)
    public void testToStringBuilder_WrongArrayType() {
        Object wrong = new Integer[]{1, 2, 3};
        CharacterArrayConversions.toStringBuilder(wrong, dummyConverter());
    }

    @Test(expected = ClassCastException.class)
    public void testToStringBuffer_WrongArrayType() {
        Object wrong = new Object[]{new Object()};
        CharacterArrayConversions.toStringBuffer(wrong, dummyConverter());
    }

    /* ---------------------------------------------------------------------- */
    /*  4. Large input test (stress)                                          */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testToString_LargeArray() {
        int size = 10_000;
        Character[] input = new Character[size];
        for (int i = 0; i < size; i++) {
            input[i] = 'x';
        }
        String result = CharacterArrayConversions.toString(input, dummyConverter());
        assertEquals(size, result.length());
        for (int i = 0; i < size; i++) {
            assertEquals('x', result.charAt(i));
        }
    }
}
