package com.cedarsoftware.util;

import com.cedarsoftware.util.TestUtil;
import org.junit.Test;
import static org.junit.Assert.*;

public class TestUtil_checkContainsIgnoreCase_2_SBDTest {

    @Test
    public void testCheckContainsIgnoreCase() {
        // Positive case: all tokens present in correct order, different cases
        String source = "Error: Unable to locate the USER profile for ID 12345.";
        assertTrue("All tokens should be found in order ignoring case",
                TestUtil.checkContainsIgnoreCase(source, "error", "user", "12345"));

        // Negative case: token missing
        assertFalse("Missing token should cause false",
                TestUtil.checkContainsIgnoreCase(source, "error", "missingToken", "12345"));

        // Negative case: tokens present but out of order
        assertFalse("Tokens out of order should cause false",
                TestUtil.checkContainsIgnoreCase(source, "12345", "error", "user"));

        // Edge case: empty 'contains' array should return true (nothing to check)
        assertTrue("Empty contains array should return true",
                TestUtil.checkContainsIgnoreCase(source));

        // Edge case: source is null – method should throw NPE (as per implementation)
        try {
            TestUtil.checkContainsIgnoreCase(null, "any");
            fail("Expected NullPointerException when source is null");
        } catch (NullPointerException expected) {
            // expected
        }
    }
}
