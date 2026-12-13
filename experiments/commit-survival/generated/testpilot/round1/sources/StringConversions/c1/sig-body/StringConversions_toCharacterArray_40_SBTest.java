package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringConversions_toCharacterArray_40_SBTest {

    @Test
    public void testToCharacterArray() {
        // Test with a regular String
        String str = "abc";
        Character[] result = StringConversions.toCharacterArray(str, null);
        assertNotNull("Result should not be null", result);
        assertEquals("Length should match input string length", str.length(), result.length);
        assertArrayEquals("Characters should be converted correctly",
                new Character[]{'a', 'b', 'c'}, result);

        // Test with an empty String
        String empty = "";
        Character[] emptyResult = StringConversions.toCharacterArray(empty, null);
        assertNotNull("Result for empty string should not be null", emptyResult);
        assertEquals("Empty string should produce zero-length array", 0, emptyResult.length);

        // Test with a CharSequence implementation (StringBuilder)
        StringBuilder sb = new StringBuilder("XYZ");
        Character[] sbResult = StringConversions.toCharacterArray(sb, null);
        assertNotNull("Result should not be null for StringBuilder", sbResult);
        assertEquals("Length should match StringBuilder length", sb.length(), sbResult.length);
        assertArrayEquals("StringBuilder characters should be converted correctly",
                new Character[]{'X', 'Y', 'Z'}, sbResult);

        // Test that a non‑CharSequence argument throws ClassCastException
        try {
            StringConversions.toCharacterArray(Integer.valueOf(123), null);
            fail("Expected ClassCastException when passing a non‑CharSequence");
        } catch (ClassCastException expected) {
            // expected exception
        }
    }
}
