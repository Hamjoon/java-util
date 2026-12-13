package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_equalsIgnoreCase_3_SBUTest {

    @Test
    public void testEqualsIgnoreCase() {
        // Same object reference should be true
        CharSequence sameRef = "HelloWorld";
        assertTrue(StringUtilities.equalsIgnoreCase(sameRef, sameRef));

        // Both null should be true
        assertTrue(StringUtilities.equalsIgnoreCase(null, null));

        // One null should be false
        assertFalse(StringUtilities.equalsIgnoreCase(null, "test"));
        assertFalse(StringUtilities.equalsIgnoreCase("test", null));

        // Different lengths should be false
        assertFalse(StringUtilities.equalsIgnoreCase("abc", "ab"));

        // Case‑insensitive equality
        assertTrue(StringUtilities.equalsIgnoreCase("TeSt", "tEsT"));
        assertTrue(StringUtilities.equalsIgnoreCase(new StringBuilder("Case"), new StringBuffer("cASE")));

        // Different content should be false
        assertFalse(StringUtilities.equalsIgnoreCase("Hello", "World"));

        // Empty strings
        assertTrue(StringUtilities.equalsIgnoreCase("", ""));
        // Empty vs non‑empty
        assertFalse(StringUtilities.equalsIgnoreCase("", "a"));
    }
}
