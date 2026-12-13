package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_isEmpty_8_SBDTest {

    @Test
    public void testIsEmpty() {
        // null and empty strings are considered empty
        assertTrue(StringUtilities.isEmpty(null));
        assertTrue(StringUtilities.isEmpty(""));
        
        // strings that contain only whitespace are considered empty
        assertTrue(StringUtilities.isEmpty("   "));
        assertTrue(StringUtilities.isEmpty("\t\n\r"));
        
        // non‑whitespace characters make the CharSequence non‑empty
        assertFalse(StringUtilities.isEmpty("a"));
        assertFalse(StringUtilities.isEmpty(" a "));
        assertFalse(StringUtilities.isEmpty("0"));
        
        // also works with other CharSequence implementations
        assertTrue(StringUtilities.isEmpty(new StringBuilder()));
        assertTrue(StringUtilities.isEmpty(new StringBuilder("   ")));
        assertFalse(StringUtilities.isEmpty(new StringBuilder("x")));
    }
}
