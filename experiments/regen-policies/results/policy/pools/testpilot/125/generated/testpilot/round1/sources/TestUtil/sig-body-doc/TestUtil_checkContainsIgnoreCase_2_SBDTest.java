package com.cedarsoftware.util;

import com.cedarsoftware.util.TestUtil;
import org.junit.Test;
import static org.junit.Assert.*;

public class TestUtil_checkContainsIgnoreCase_2_SBDTest {

    @Test
    public void testCheckContainsIgnoreCase() {
        // A source string with mixed case and punctuation.
        String source = "Error: Invalid user ID, please check the credentials.";

        // Positive case: all tokens appear in the source, in the given order, ignoring case.
        assertTrue("All tokens should be found in order, case‑insensitively",
                TestUtil.checkContainsIgnoreCase(source, "invalid", "USER", "credentials"));

        // Negative case 1: a token is missing.
        assertFalse("Missing token should cause a false result",
                TestUtil.checkContainsIgnoreCase(source, "invalid", "missingToken"));

        // Negative case 2: tokens are present but out of order.
        assertFalse("Tokens out of order should cause a false result",
                TestUtil.checkContainsIgnoreCase(source, "credentials", "invalid"));

        // Edge case: empty varargs should return true (nothing to check).
        assertTrue("Empty contains array should return true",
                TestUtil.checkContainsIgnoreCase(source));

        // Edge case: source is null – the method will throw a NullPointerException,
        // which we verify by expecting the exception.
        try {
            TestUtil.checkContainsIgnoreCase(null, "anything");
            fail("Expected NullPointerException when source is null");
        } catch (NullPointerException expected) {
            // expected behavior
        }
    }
}
