package com.cedarsoftware.util;

import com.cedarsoftware.util.TestUtil;
import org.junit.Test;
import static org.junit.Assert.*;

public class TestUtil_assertContainsIgnoreCase_1_SBTest {

    @Test
    public void testAssertContainsIgnoreCase() {
        // Positive case: all substrings are present ignoring case and in order
        String source = "The quick Brown Fox jumps over the lazy DOG.";
        // should not throw any AssertionError (or any other exception)
        TestUtil.assertContainsIgnoreCase(source,
                "the", "QUICK", "brown", "fox", "JUMPS", "OVER", "lazy", "dog");

        // Negative case: a substring is missing – we expect an exception
        try {
            TestUtil.assertContainsIgnoreCase(source, "cat");
            fail("Expected an exception because 'cat' is not present in the source string.");
        } catch (Throwable e) {
            // The original implementation may throw AssertionError or
            // StringIndexOutOfBoundsException – we only care that something is thrown.
            assertNotNull(e);
            // Verify that the message mentions the missing token for easier debugging
            assertTrue(e.getMessage().contains("'cat' not found"));
        }

        // Negative case: substrings are present but out of order – should also fail
        try {
            TestUtil.assertContainsIgnoreCase(source, "dog", "the");
            fail("Expected an exception because substrings are out of order.");
        } catch (Throwable e) {
            assertNotNull(e);
            // The method checks order by moving the search window forward,
            // so the second token will not be found after the first.
            assertTrue(e.getMessage().contains("'the' not found"));
        }
    }
}
