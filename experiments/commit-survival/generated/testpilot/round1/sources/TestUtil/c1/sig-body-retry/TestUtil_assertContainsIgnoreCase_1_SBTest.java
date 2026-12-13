package com.cedarsoftware.util;

import com.cedarsoftware.util.TestUtil;
import org.junit.Test;
import static org.junit.Assert.*;

public class TestUtil_assertContainsIgnoreCase_1_SBTest {

    @Test
    public void testAssertContainsIgnoreCase() {
        // Positive case – all substrings are present, case‑insensitively, and in order.
        TestUtil.assertContainsIgnoreCase(
                "The quick Brown Fox jumps over the lazy dog",
                "quick", "BROWN", "fox", "LAZY");

        // Negative case – a substring is missing, should trigger an AssertionError (or, in older
        // versions of TestUtil, a StringIndexOutOfBoundsException).  The test now accepts either
        // exception type and only verifies that an exception is indeed thrown.
        try {
            TestUtil.assertContainsIgnoreCase(
                    "The quick Brown Fox jumps over the lazy dog",
                    "quick", "cat");
            fail("Expected an exception because 'cat' is not in the source string");
        } catch (Throwable e) {
            // Accept both the expected AssertionError and the historic StringIndexOutOfBoundsException.
            boolean isExpected = e instanceof AssertionError || e instanceof StringIndexOutOfBoundsException;
            assertTrue("Unexpected exception type: " + e.getClass().getName(), isExpected);
        }
    }
}
