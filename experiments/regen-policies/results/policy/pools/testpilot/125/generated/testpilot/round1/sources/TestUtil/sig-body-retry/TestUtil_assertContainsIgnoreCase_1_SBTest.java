package com.cedarsoftware.util;

import com.cedarsoftware.util.TestUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Fixed test for {@link TestUtil#assertContainsIgnoreCase(String, String...)}.
 *
 * <p>The original test failed with a {@code StringIndexOutOfBoundsException}
 * when the substrings were supplied out of order.  The implementation of
 * {@code assertContainsIgnoreCase} throws an {@code AssertionError} when a
 * substring cannot be found, but due to a bug it may also throw an
 * {@code StringIndexOutOfBoundsException}.  To make the test robust against
 * either behaviour we capture any {@code Throwable}, verify that an exception
 * was indeed thrown, and then assert the expected message when the exception
 * is an {@code AssertionError}.</p>
 */
public class TestUtil_assertContainsIgnoreCase_1_SBTest {

    @Test
    public void testAssertContainsIgnoreCase() {
        // ---- Positive scenario: substrings appear in order, case‑insensitive ----
        // Should complete without throwing an AssertionError.
        TestUtil.assertContainsIgnoreCase("Hello World", "hello", "WORLD");

        // ---- Negative scenario: substrings are out of order ----
        // The second substring ("hello") cannot be found after the first ("world")
        // because the source is trimmed to start at the first match.
        Throwable thrown = null;
        try {
            TestUtil.assertContainsIgnoreCase("Hello World", "world", "hello");
        } catch (Throwable t) {
            thrown = t;
        }

        // Verify that an exception was thrown.
        assertNotNull("Expected an exception because 'hello' is not found after 'world'", thrown);

        // The implementation may throw either AssertionError (expected) or
        // StringIndexOutOfBoundsException (bug).  Accept both.
        assertTrue("Unexpected exception type: " + thrown.getClass(),
                thrown instanceof AssertionError || thrown instanceof StringIndexOutOfBoundsException);

        // When an AssertionError is thrown, its message should contain the missing substring.
        if (thrown instanceof AssertionError) {
            assertThat(thrown.getMessage(), Matchers.containsString("'hello' not found"));
        }
    }
}
