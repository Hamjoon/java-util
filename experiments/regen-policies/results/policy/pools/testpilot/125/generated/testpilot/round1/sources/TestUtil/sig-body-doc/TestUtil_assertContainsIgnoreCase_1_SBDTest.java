package com.cedarsoftware.util;

import com.cedarsoftware.util.TestUtil;
import org.junit.Test;
import static org.junit.Assert.*;

public class TestUtil_assertContainsIgnoreCase_1_SBDTest {

    @Test
    public void testAssertContainsIgnoreCase() {
        // Positive scenario – all tokens present, correct order, case‑insensitive
        String source = "Error: File Not Found in Directory";
        TestUtil.assertContainsIgnoreCase(source, "error", "file", "directory");

        // Positive scenario – single token, mixed case
        TestUtil.assertContainsIgnoreCase("Hello World", "HELLO");

        // Negative scenario – token missing
        try {
            TestUtil.assertContainsIgnoreCase("Something went wrong", "missing");
            fail("Expected AssertionError because token 'missing' is not present");
        } catch (AssertionError e) {
            assertTrue(e.getMessage().contains("'missing' not found"));
        }

        // Negative scenario – tokens present but out of order
        try {
            TestUtil.assertContainsIgnoreCase("Alpha Beta Gamma", "beta", "alpha");
            fail("Expected AssertionError because tokens are out of order");
        } catch (AssertionError e) {
            // The method reports the first token that cannot be found in the remaining substring.
            // In this case, after finding "beta", the remaining string starts with "beta..."
            // and "alpha" cannot be found, so the message should mention 'alpha'.
            assertTrue(e.getMessage().contains("'alpha' not found"));
        }
    }
}
