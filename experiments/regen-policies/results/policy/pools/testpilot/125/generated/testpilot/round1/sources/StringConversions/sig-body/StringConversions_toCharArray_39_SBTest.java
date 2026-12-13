package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class StringConversions_toCharArray_39_SBTest {

    @Test
    public void testToCharArray() {
        // 1. Normal non‑empty string – should return the exact char array
        char[] result = StringConversions.toCharArray("abc", null);
        assertArrayEquals(new char[]{'a', 'b', 'c'}, result);

        // 2. Empty string – should return the shared EMPTY_CHAR_ARRAY constant
        char[] emptyResult = StringConversions.toCharArray("", null);
        assertEquals(0, emptyResult.length); // length must be zero

        // Verify that the returned array is the same instance as the internal constant
        try {
            Field emptyField = StringConversions.class.getDeclaredField("EMPTY_CHAR_ARRAY");
            emptyField.setAccessible(true);
            char[] emptyConst = (char[]) emptyField.get(null);
            assertSame("Empty result should be the shared EMPTY_CHAR_ARRAY", emptyConst, emptyResult);
        } catch (Exception e) {
            fail("Unable to access EMPTY_CHAR_ARRAY via reflection: " + e);
        }

        // 3. Object with a custom toString – conversion should use that string
        Object custom = new Object() {
            @Override public String toString() {
                return "XYZ";
            }
        };
        char[] customResult = StringConversions.toCharArray(custom, null);
        assertArrayEquals(new char[]{'X', 'Y', 'Z'}, customResult);
    }
}
