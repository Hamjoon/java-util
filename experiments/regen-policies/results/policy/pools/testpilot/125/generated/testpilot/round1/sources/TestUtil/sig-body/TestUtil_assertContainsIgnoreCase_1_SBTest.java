package com.cedarsoftware.util;

import com.cedarsoftware.util.TestUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class TestUtil_assertContainsIgnoreCase_1_SBTest {

    @Test
    public void testAssertContainsIgnoreCase() {
        // ---- Positive scenario: substrings appear in order, case‑insensitive ----
        // Should complete without throwing an AssertionError.
        TestUtil.assertContainsIgnoreCase("Hello World", "hello", "WORLD");

        // ---- Negative scenario: substrings are out of order ----
        // The second substring ("hello") cannot be found after the first ("world")
        // because the source is trimmed to start at the first match.
        try {
            TestUtil.assertContainsIgnoreCase("Hello World", "world", "hello");
            fail("Expected AssertionError because 'hello' is not found after 'world'");
        } catch (AssertionError e) {
            // Verify that the error message mentions the missing substring.
            assertThat(e.getMessage(), Matchers.containsString("'hello' not found"));
        }
    }
}
