package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_equals_2_SDTest {

    @Test
    public void testEquals() {
        // both null should be considered equal
        assertTrue(StringUtilities.equals(null, null));

        // one null and one non‑null should not be equal
        assertFalse(StringUtilities.equals(null, "test"));
        assertFalse(StringUtilities.equals("test", null));

        // empty strings are equal
        assertTrue(StringUtilities.equals("", ""));

        // identical non‑empty strings are equal
        assertTrue(StringUtilities.equals("abc", "abc"));

        // strings that differ in case are not equal (method is case‑sensitive)
        assertFalse(StringUtilities.equals("abc", "abC"));

        // strings with whitespace are compared literally
        assertTrue(StringUtilities.equals(" a b ", " a b "));

        // strings of different lengths are not equal
        assertFalse(StringUtilities.equals("abc", "abcd"));

        // large strings with the same content are equal
        String long1 = new String(new char[1000]).replace('\0', 'x');
        String long2 = new String(new char[1000]).replace('\0', 'x');
        assertTrue(StringUtilities.equals(long1, long2));

        // large strings that differ are not equal
        String long3 = long1 + "y";
        assertFalse(StringUtilities.equals(long1, long3));
    }
}
