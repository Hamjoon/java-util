package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringConversions_toCharacterArray_40_SBTest {

    @Test
    public void testToCharacterArray() {
        // Normal String
        String s = "abc";
        Character[] result = StringConversions.toCharacterArray(s, null);
        assertArrayEquals(new Character[]{'a', 'b', 'c'}, result);

        // Empty String
        Character[] empty = StringConversions.toCharacterArray("", null);
        assertEquals(0, empty.length);

        // StringBuilder (any CharSequence)
        StringBuilder sb = new StringBuilder("XYZ");
        Character[] result2 = StringConversions.toCharacterArray(sb, null);
        assertArrayEquals(new Character[]{'X', 'Y', 'Z'}, result2);

        // Null input should throw NullPointerException
        try {
            StringConversions.toCharacterArray(null, null);
            fail("Expected NullPointerException for null input");
        } catch (NullPointerException e) {
            // expected
        }

        // Non‑CharSequence input should throw ClassCastException
        try {
            StringConversions.toCharacterArray(12345, null);
            fail("Expected ClassCastException for non‑CharSequence input");
        } catch (ClassCastException e) {
            // expected
        }
    }
}
