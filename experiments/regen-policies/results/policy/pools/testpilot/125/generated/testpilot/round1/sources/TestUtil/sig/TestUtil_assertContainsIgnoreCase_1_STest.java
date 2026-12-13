package com.cedarsoftware.util;

import com.cedarsoftware.util.TestUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link TestUtil#assertContainsIgnoreCase(String, String...)}.
 */
public class TestUtil_assertContainsIgnoreCase_1_STest {

    @Test
    public void testAssertContainsIgnoreCase() {
        // Positive case: all substrings are present ignoring case.
        String source = "Hello World, this is a Test.";
        // Should not throw any AssertionError.
        TestUtil.assertContainsIgnoreCase(source, "hello", "WORLD", "test");

        // Negative case: one of the substrings is missing.
        try {
            TestUtil.assertContainsIgnoreCase(source, "missing");
            fail("Expected AssertionError because 'missing' is not contained in the source string.");
        } catch (AssertionError e) {
            // Verify that the error message mentions the missing substring.
            assertThat(e.getMessage(), Matchers.containsString("missing"));
        }
    }
}
