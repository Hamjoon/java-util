package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_hashCodeIgnoreCase_30_SDTest {

    @Test
    public void testHashCodeIgnoreCase() {
        // Same characters, different case – hash codes must be equal
        String lower = "JUnitTestString";
        String upper = lower.toUpperCase(); // creates a new String, but only for test data
        assertEquals("Hash codes should be case‑insensitive",
                StringUtilities.hashCodeIgnoreCase(lower),
                StringUtilities.hashCodeIgnoreCase(upper));

        // Empty string – hash code should be 0 (same as String.hashCode())
        assertEquals("Empty string hash code should be 0",
                0,
                StringUtilities.hashCodeIgnoreCase(""));

        // Null input – defined to return 0 (consistent with empty string handling)
        assertEquals("Null input should yield hash code 0",
                0,
                StringUtilities.hashCodeIgnoreCase(null));

        // Different strings – hash codes should differ (high probability, not a guarantee)
        String s1 = "differentOne";
        String s2 = "differentTwo";
        int hash1 = StringUtilities.hashCodeIgnoreCase(s1);
        int hash2 = StringUtilities.hashCodeIgnoreCase(s2);
        assertNotEquals("Different strings should produce different hash codes", hash1, hash2);

        // Unicode characters – case‑insensitive handling must still match
        String unicodeLower = "café";
        String unicodeUpper = "CAFÉ";
        assertEquals("Unicode case‑insensitive hash codes must match",
                StringUtilities.hashCodeIgnoreCase(unicodeLower),
                StringUtilities.hashCodeIgnoreCase(unicodeUpper));
    }
}
