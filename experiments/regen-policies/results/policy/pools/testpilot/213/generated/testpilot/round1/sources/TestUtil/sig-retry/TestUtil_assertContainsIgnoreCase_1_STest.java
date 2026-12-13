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

        // Negative case: one substring is missing – should throw an AssertionError (or at least some exception).
        boolean threw = false;
        try {
            TestUtil.assertContainsIgnoreCase("Hello World", "hello", "missing");
        } catch (Throwable e) {
            threw = true;
            // If the implementation throws an AssertionError we can verify the message.
            if (e instanceof AssertionError) {
                assertTrue("Error message should mention the missing token",
                        e.getMessage().toLowerCase().contains("missing"));
            } else {
                // If a different exception is thrown (e.g., StringIndexOutOfBoundsException),
                // treat it as a failure of the assertion logic.
                fail("Unexpected exception type thrown: " + e.getClass().getName() + " – " + e.getMessage());
            }
        }
        if (!threw) {
            fail("assertContainsIgnoreCase did not throw an AssertionError when a required substring was absent.");
        }
    }
}
