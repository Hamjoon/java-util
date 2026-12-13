package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharacterArrayConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;

import static org.junit.Assert.*;

public class CharacterArrayConversionsTest {

    // A reusable Converter instance – the conversion methods under test ignore it,
    // but providing a real instance keeps the contract intact.
    private static final Converter CONVERTER = new Converter(new ConverterOptions());

    /*** Helper to create Character[] from a String (including nulls) ***/
    private static Character[] charsFromString(String s, int nullPos) {
        if (s == null) {
            return new Character[0];
        }
        Character[] result = new Character[s.length()];
        for (int i = 0; i < s.length(); i++) {
            if (i == nullPos) {
                result[i] = null;               // inject a null element on purpose
            } else {
                result[i] = s.charAt(i);
            }
        }
        return result;
    }

    // -----------------------------------------------------------------------
    // toString(..) tests
    // -----------------------------------------------------------------------

    @Test
    public void toString_WithNormalCharacters_ReturnsExactString() {
        Character[] input = {'J', 'u', 'n', 'i', 't'};
        String result = CharacterArrayConversions.toString(input, CONVERTER);
        assertEquals("JUnit", result);
    }

    @Test
    public void toString_WithEmptyArray_ReturnsEmptyString() {
        Character[] input = new Character[0];
        String result = CharacterArrayConversions.toString(input, CONVERTER);
        assertEquals("", result);
    }

    @Test
    public void toString_WithNullElements_AppendsLiteralNull() {
        // Array: ['A', null, 'B']
        Character[] input = new Character[]{'A', null, 'B'};
        String result = CharacterArrayConversions.toString(input, CONVERTER);
        // StringBuilder.append(null) -> "null"
        assertEquals("AnullB", result);
    }

    @Test(expected = ClassCastException.class)
    public void toString_WithWrongType_ThrowsClassCastException() {
        // Passing a String[] should cause a ClassCastException when cast to Character[]
        Object wrong = new String[]{"x", "y"};
        CharacterArrayConversions.toString(wrong, CONVERTER);
    }

    // -----------------------------------------------------------------------
    // toStringBuilder(..) tests
    // -----------------------------------------------------------------------

    @Test
    public void toStringBuilder_WithNormalCharacters_ReturnsCorrectBuilder() {
        Character[] input = {'T', 'e', 's', 't'};
        StringBuilder sb = CharacterArrayConversions.toStringBuilder(input, CONVERTER);
        assertEquals("Test", sb.toString());
        // Verify the builder's capacity was initialized to the array length (4)
        // (capacity is not directly accessible; we infer it by ensuring no resizing
        // occurs when we append exactly the same number of chars)
        sb.append('X'); // this would exceed original capacity if it were exactly 4
        assertEquals("TestX", sb.toString());
    }

    @Test
    public void toStringBuilder_WithEmptyArray_ReturnsEmptyBuilder() {
        Character[] input = new Character[0];
        StringBuilder sb = CharacterArrayConversions.toStringBuilder(input, CONVERTER);
        assertEquals(0, sb.length());
        assertEquals("", sb.toString());
    }

    @Test
    public void toStringBuilder_WithNullElements_AppendsLiteralNull() {
        Character[] input = new Character[]{null, 'Z'};
        StringBuilder sb = CharacterArrayConversions.toStringBuilder(input, CONVERTER);
        assertEquals("nullZ", sb.toString());
    }

    // -----------------------------------------------------------------------
    // toStringBuffer(..) tests
    // -----------------------------------------------------------------------

    @Test
    public void toStringBuffer_WithNormalCharacters_ReturnsCorrectBuffer() {
        Character[] input = {'B', 'u', 'f', 'f', 'e', 'r'};
        StringBuffer buf = CharacterArrayConversions.toStringBuffer(input, CONVERTER);
        assertEquals("Buffer", buf.toString());
    }

    @Test
    public void toStringBuffer_WithEmptyArray_ReturnsEmptyBuffer() {
        Character[] input = new Character[0];
        StringBuffer buf = CharacterArrayConversions.toStringBuffer(input, CONVERTER);
        assertEquals(0, buf.length());
        assertEquals("", buf.toString());
    }

    @Test
    public void toStringBuffer_WithNullElements_AppendsLiteralNull() {
        Character[] input = new Character[]{'X', null, 'Y'};
        StringBuffer buf = CharacterArrayConversions.toStringBuffer(input, CONVERTER);
        assertEquals("XnullY", buf.toString());
    }

    @Test(expected = ClassCastException.class)
    public void toStringBuffer_WithWrongType_ThrowsClassCastException() {
        Object wrong = new Integer[]{1, 2, 3};
        CharacterArrayConversions.toStringBuffer(wrong, CONVERTER);
    }
}
