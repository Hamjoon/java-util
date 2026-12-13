package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringConversions_toCharacterArray_40_SBTest {

    @Test
    public void testToCharacterArray() {
        // Normal String input
        String str = "abc";
        Character[] result = StringConversions.toCharacterArray(str, null);
        assertNotNull("Result should not be null", result);
        assertArrayEquals("Characters should match the input string", new Character[]{'a', 'b', 'c'}, result);

        // Empty String input
        String empty = "";
        Character[] emptyResult = StringConversions.toCharacterArray(empty, null);
        assertNotNull("Result for empty string should not be null", emptyResult);
        assertEquals("Empty string should produce array of length 0", 0, emptyResult.length);

        // StringBuilder input (any CharSequence)
        StringBuilder sb = new StringBuilder("XYZ");
        Character[] sbResult = StringConversions.toCharacterArray(sb, null);
        assertArrayEquals("StringBuilder should be handled like a CharSequence", new Character[]{'X', 'Y', 'Z'}, sbResult);

        // Non‑CharSequence input should throw ClassCastException
        try {
            StringConversions.toCharacterArray(12345, null);
            fail("Expected ClassCastException when passing a non‑CharSequence");
        } catch (ClassCastException e) {
            // expected
        }
    }
}
