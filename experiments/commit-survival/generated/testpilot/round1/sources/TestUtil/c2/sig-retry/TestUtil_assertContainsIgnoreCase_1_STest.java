package com.cedarsoftware.util;

import com.cedarsoftware.util.TestUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link TestUtil#assertContainsIgnoreCase(String, String[])}.
 */
public class TestUtil_assertContainsIgnoreCase_1_STest {

    @Test
    public void testAssertContainsIgnoreCase() {
        // Positive case – all substrings are present ignoring case.
        TestUtil.assertContainsIgnoreCase(
                "The quick brown Fox jumps over the lazy dog",
                new String[]{"quick", "FOX", "LAZY", "Dog"}
        );

        // Negative case – at least one substring is missing; an AssertionError should be thrown.
        try {
            TestUtil.assertContainsIgnoreCase(
                    "The quick brown Fox jumps over the lazy dog",
                    new String[]{"quick", "cat"}
            );
            fail("Expected AssertionError because 'cat' is not contained in the source string.");
        } catch (AssertionError e) {
            // Verify that the error message mentions the missing substring.
            assertThat(e.getMessage(), Matchers.containsString("cat"));
        }
    }
}
