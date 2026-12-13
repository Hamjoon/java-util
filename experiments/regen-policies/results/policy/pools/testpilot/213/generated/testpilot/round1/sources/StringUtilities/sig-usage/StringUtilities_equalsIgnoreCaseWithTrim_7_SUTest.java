package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_equalsIgnoreCaseWithTrim_7_SUTest {

    @Test
    public void testEqualsIgnoreCaseWithTrim() {
        // basic case‑insensitive comparison with surrounding whitespace
        assertTrue(StringUtilities.equalsIgnoreCaseWithTrim(" Text ", "text"));
        assertTrue(StringUtilities.equalsIgnoreCaseWithTrim("\tHello\n", "hello"));
        assertTrue(StringUtilities.equalsIgnoreCaseWithTrim("  MiXeD CaSe  ", "mixed case"));

        // different strings should return false
        assertFalse(StringUtilities.equalsIgnoreCaseWithTrim("Hello", "World"));
        assertFalse(StringUtilities.equalsIgnoreCaseWithTrim("Hello ", "Helloo"));
        assertFalse(StringUtilities.equalsIgnoreCaseWithTrim("  abc", "def  "));

        // null handling – both null should be considered equal, one null should be false
        assertTrue(StringUtilities.equalsIgnoreCaseWithTrim(null, null));
        assertFalse(StringUtilities.equalsIgnoreCaseWithTrim(null, "notnull"));
        assertFalse(StringUtilities.equalsIgnoreCaseWithTrim("notnull", null));
    }
}
