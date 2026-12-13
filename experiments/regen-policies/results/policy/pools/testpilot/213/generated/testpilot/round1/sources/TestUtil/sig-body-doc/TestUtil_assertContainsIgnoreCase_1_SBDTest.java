package com.cedarsoftware.util;

import com.cedarsoftware.util.TestUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class TestUtil_assertContainsIgnoreCase_1_SBDTest {

    @Test
    public void testAssertContainsIgnoreCase() {
        // ----- happy path ----------------------------------------------------
        String source = "Error: Invalid USER input at line 10.";
        // All tokens are present, case‑insensitive and in the correct order.
        TestUtil.assertContainsIgnoreCase(source, "error", "user", "LINE");

        // ----- missing token -------------------------------------------------
        try {
            TestUtil.assertContainsIgnoreCase(source, "error", "missing");
            fail("Expected AssertionError because token 'missing' is not in the source");
        } catch (AssertionError e) {
            // The message should contain the token that could not be found.
            assertThat(e.getMessage(), Matchers.containsString("'missing' not found"));
        }

        // ----- wrong order ---------------------------------------------------
        try {
            // 'line' appears after 'error' in the source, so asking for "line" then "error"
            // should fail because after finding "line" the remaining substring no longer contains "error".
            TestUtil.assertContainsIgnoreCase(source, "line", "error");
            fail("Expected AssertionError because tokens are supplied in the wrong order");
        } catch (AssertionError e) {
            // The failure message should reference the token that could not be found after the previous one.
            assertThat(e.getMessage(), Matchers.containsString("'error' not found"));
        }
    }
}
