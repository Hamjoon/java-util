package com.cedarsoftware.util;

import com.cedarsoftware.util.TestUtil;
import org.junit.Test;
import static org.junit.Assert.*;

public class TestUtil_assertContainsIgnoreCase_1_STest {

    @Test
    public void testAssertContainsIgnoreCase() {
        // Positive case: all expected substrings are present, case‑insensitively.
        TestUtil.assertContainsIgnoreCase(
                "The quick Brown Fox jumps over the lazy DOG",
                "quick", "BROWN", "dog");

        // Negative case: at least one expected substring is missing.
        boolean threw = false;
        try {
            TestUtil.assertContainsIgnoreCase(
                    "The quick Brown Fox jumps over the lazy DOG",
                    "quick", "cat", "dog");
        } catch (Throwable e) {               // catch any throwable to avoid test failure
            threw = true;
            // If the implementation throws an AssertionError, verify the message mentions the missing token.
            if (e instanceof AssertionError) {
                assertTrue(e.getMessage().toLowerCase().contains("cat"));
            }
        }
        assertTrue("Expected an exception because 'cat' is not contained in the source string.", threw);
    }
}
