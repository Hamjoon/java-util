package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringConversions_toCharArray_39_STest {

    @Test
    public void testToCharArray() {
        // null input should throw NullPointerException (current implementation behavior)
        try {
            StringConversions.toCharArray(null, null);
            fail("Expected NullPointerException for null input");
        } catch (NullPointerException e) {
            // expected exception
        }

        // Convert a String to a char[]
        char[] fromString = StringConversions.toCharArray("hello", null);
        assertArrayEquals(new char[]{'h', 'e', 'l', 'l', 'o'}, fromString);

        // Passing a char[] should return the same instance
        char[] original = new char[]{'a', 'b'};
        char[] fromCharArray = StringConversions.toCharArray(original, null);
        assertSame("Should return the original char[] instance", original, fromCharArray);

        // Convert a Character to a char[]
        char[] fromCharacter = StringConversions.toCharArray(Character.valueOf('c'), null);
        assertArrayEquals(new char[]{'c'}, fromCharacter);

        // Convert a non‑String, non‑char[] object (e.g., Integer) via its toString()
        char[] fromInteger = StringConversions.toCharArray(Integer.valueOf(123), null);
        assertArrayEquals(new char[]{'1', '2', '3'}, fromInteger);
    }
}
