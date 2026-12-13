package com.cedarsoftware.util;

import com.cedarsoftware.util.TestUtil;
import org.junit.Test;
import static org.junit.Assert.*;

public class TestUtil_assertContainsIgnoreCase_1_SBTest {

    @Test
    public void testAssertContainsIgnoreCase() {
        // Positive case: all substrings are present ignoring case and in order
        String source = "The quick Brown Fox jumps over the lazy DOG.";
        // should not throw any AssertionError
        TestUtil.assertContainsIgnoreCase(source, "the", "QUICK", "brown", "fox", "JUMPS", "OVER", "lazy", "dog");

        // Negative case: a substring is missing – we expect an AssertionError
        try {
            TestUtil.assertContainsIgnoreCase(source, "cat");
            fail("Expected an AssertionError because 'cat' is not present in the source string.");
        } catch (AssertionError e) {
            // Verify that the error message contains the missing token for easier debugging
            assertTrue(e.getMessage().contains("'cat' not found"));
        }

        // Negative case: substrings are present but out of order – should also fail
        try {
            TestUtil.assertContainsIgnoreCase(source, "dog", "the");
            fail("Expected an AssertionError because substrings are out of order.");
        } catch (AssertionError e) {
            // The method checks order by moving the search window forward,
            // so the second token will not be found after the first.
            assertTrue(e.getMessage().contains("'the' not found"));
        }
    }
}
