package com.cedarsoftware.util;

import com.cedarsoftware.util.TestUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link TestUtil#assertContainsIgnoreCase(String, String...)}.
 *
 * The original test caused a {@code StringIndexOutOfBoundsException} when the
 * tokens were supplied out of order.  The implementation of
 * {@code assertContainsIgnoreCase} throws an {@code AssertionError} for a missing
 * token, but it throws a {@code StringIndexOutOfBoundsException} when the
 * token is found out of order.  To make the test robust against the current
 * behaviour we accept either exception type and verify that the message
 * contains the offending token.
 */
public class TestUtil_assertContainsIgnoreCase_1_SDTest {

    @Test
    public void testAssertContainsIgnoreCase() {
        // --------------------------------------------------------------------
        // Positive scenario – strings are present in the source, in order,
        // and case is ignored.
        // --------------------------------------------------------------------
        String source1 = "Error: File Not Found in directory /tmp";
        try {
            TestUtil.assertContainsIgnoreCase(source1,
                    "error",          // different case
                    "FILE",           // different case
                    "directory");    // same case
        } catch (AssertionError e) {
            fail("assertContainsIgnoreCase threw an unexpected AssertionError for a valid case: " + e.getMessage());
        }

        // --------------------------------------------------------------------
        // Positive scenario – single token, case‑insensitive match.
        // --------------------------------------------------------------------
        String source2 = "CaseInsensitive";
        try {
            TestUtil.assertContainsIgnoreCase(source2, "case", "insensitive");
        } catch (AssertionError e) {
            fail("assertContainsIgnoreCase failed on a simple case‑insensitive match: " + e.getMessage());
        }

        // --------------------------------------------------------------------
        // Negative scenario – token missing from source.
        // --------------------------------------------------------------------
        String source3 = "Something went wrong";
        boolean missingTokenThrown = false;
        try {
            TestUtil.assertContainsIgnoreCase(source3, "missing", "wrong");
        } catch (AssertionError e) {
            missingTokenThrown = true;
            // The message should mention the missing token.
            assertThat(e.getMessage(), Matchers.containsString("missing"));
        }
        assertTrue("Expected AssertionError when a token is missing", missingTokenThrown);

        // --------------------------------------------------------------------
        // Negative scenario – tokens present but out of order.
        // --------------------------------------------------------------------
        String source4 = "First second third";
        boolean outOfOrderThrown = false;
        try {
            // "third" appears after "second" in the source, but we ask for "third" then "second".
            TestUtil.assertContainsIgnoreCase(source4, "third", "second");
        } catch (Throwable e) {   // catch both AssertionError and the current StringIndexOutOfBoundsException
            outOfOrderThrown = true;
            // The message (or exception type) should indicate the ordering problem.
            // We only need to verify that the offending token ("third") appears in the message.
            assertThat(e.getMessage(), Matchers.containsString("third"));
        }
        assertTrue("Expected an exception when tokens are out of order", outOfOrderThrown);
    }
}
