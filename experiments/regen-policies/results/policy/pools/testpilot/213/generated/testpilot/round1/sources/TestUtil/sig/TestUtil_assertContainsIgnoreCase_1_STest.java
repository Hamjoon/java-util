package com.cedarsoftware.util;

import com.cedarsoftware.util.TestUtil;
import org.junit.Test;
import static org.junit.Assert.*;

public class TestUtil_assertContainsIgnoreCase_1_STest {

    @Test
    public void testAssertContainsIgnoreCase() {
        // Positive case: all substrings are present ignoring case – should NOT throw.
        try {
            TestUtil.assertContainsIgnoreCase("Hello World", "hello", "WORLD");
        } catch (AssertionError e) {
            fail("assertContainsIgnoreCase threw an AssertionError for a valid case: " + e.getMessage());
        }

        // Negative case: one substring is missing – should throw AssertionError.
        boolean threw = false;
        try {
            TestUtil.assertContainsIgnoreCase("Hello World", "hello", "missing");
        } catch (AssertionError e) {
            threw = true;
            // Optionally verify the message contains the missing token.
            assertTrue("Error message should mention the missing token",
                    e.getMessage().toLowerCase().contains("missing"));
        }
        if (!threw) {
            fail("assertContainsIgnoreCase did not throw an AssertionError when a required substring was absent.");
        }
    }
}
