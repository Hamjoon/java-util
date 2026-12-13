package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_equalsIgnoreCase_3_SBTest {

    @Test
    public void testEqualsIgnoreCase() {
        // Same reference (including null) should be true
        assertTrue(StringUtilities.equalsIgnoreCase(null, null));
        StringBuilder sb = new StringBuilder("CaseTest");
        assertTrue(StringUtilities.equalsIgnoreCase(sb, sb));

        // One null, one non‑null should be false
        assertFalse(StringUtilities.equalsIgnoreCase(null, "test"));
        assertFalse(StringUtilities.equalsIgnoreCase("test", null));

        // Different lengths should be false
        assertFalse(StringUtilities.equalsIgnoreCase("short", "longer"));

        // Case‑insensitive equality with different CharSequence implementations
        assertTrue(StringUtilities.equalsIgnoreCase("AbCdeF", "abcdef"));
        assertTrue(StringUtilities.equalsIgnoreCase(new StringBuilder("MiXeD"), "mixed"));
        assertTrue(StringUtilities.equalsIgnoreCase("Ünicöde", new StringBuilder("ünICÖDE")));

        // Same length but different characters should be false
        assertFalse(StringUtilities.equalsIgnoreCase("abc", "abd"));
        assertFalse(StringUtilities.equalsIgnoreCase(new StringBuilder("hello"), "hELLo!"));
    }
}
