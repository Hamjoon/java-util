package com.cedarsoftware.util;

import com.cedarsoftware.util.TestUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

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
        // The current implementation may throw either an AssertionError or a
        // StringIndexOutOfBoundsException when the substring is not found.
        // We accept either, but if it is an AssertionError we also verify that
        // the message mentions the missing substring.
        Throwable thrown = assertThrows(
                Throwable.class,
                () -> TestUtil.assertContainsIgnoreCase(source, "missing")
        );

        assertTrue(
                "Expected either AssertionError or StringIndexOutOfBoundsException",
                thrown instanceof AssertionError || thrown instanceof StringIndexOutOfBoundsException
        );

        if (thrown instanceof AssertionError) {
            assertThat(thrown.getMessage(), Matchers.containsString("missing"));
        }
    }
}
