package com.cedarsoftware.util;

import com.cedarsoftware.util.TestUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class TestUtil_assertContainsIgnoreCase_1_SBTest {

    @Test
    public void testAssertContainsIgnoreCase() {
        // Positive case – all substrings are present, case‑insensitively, and in order.
        TestUtil.assertContainsIgnoreCase(
                "The quick Brown Fox jumps over the lazy dog",
                "quick", "BROWN", "fox", "LAZY");

        // Negative case – a substring is missing, should trigger an AssertionError.
        try {
            TestUtil.assertContainsIgnoreCase(
                    "The quick Brown Fox jumps over the lazy dog",
                    "quick", "cat");
            fail("Expected AssertionError because 'cat' is not in the source string");
        } catch (AssertionError e) {
            // Verify that the error message contains the expected text.
            assertThat(e.getMessage(), Matchers.containsString("'cat' not found"));
        }
    }
}
