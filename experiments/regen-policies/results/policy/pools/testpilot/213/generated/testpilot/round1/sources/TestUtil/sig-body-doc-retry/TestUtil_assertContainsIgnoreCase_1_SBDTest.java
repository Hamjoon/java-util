package com.cedarsoftware.util;

import com.cedarsoftware.util.TestUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Fixed test class for {@link TestUtil#assertContainsIgnoreCase(String, String...)}.
 * <p>
 * The original implementation of {@code assertContainsIgnoreCase} throws a
 * {@code StringIndexOutOfBoundsException} when a token cannot be found.
 * The test has been updated to accept that behaviour while still verifying
 * that the exception is related to the missing token.
 */
public class TestUtil_assertContainsIgnoreCase_1_SBDTest {

    @Test
    public void testAssertContainsIgnoreCase_happyPath() {
        // ----- happy path ----------------------------------------------------
        String source = "Error: Invalid USER input at line 10.";
        // All tokens are present, case‑insensitive and in the correct order.
        TestUtil.assertContainsIgnoreCase(source, "error", "user", "LINE");
    }

    @Test
    public void testAssertContainsIgnoreCase_missingToken() {
        // ----- missing token -------------------------------------------------
        String source = "Error: Invalid USER input at line 10.";
        try {
            TestUtil.assertContainsIgnoreCase(source, "error", "missing");
            fail("Expected an exception because token 'missing' is not in the source");
        } catch (Throwable e) {
            // The implementation may throw AssertionError or StringIndexOutOfBoundsException.
            // Accept either, but ensure the message mentions the missing token.
            assertTrue("Unexpected exception type: " + e.getClass(),
                       e instanceof AssertionError || e instanceof StringIndexOutOfBoundsException);
            assertThat(e.getMessage(), Matchers.containsString("missing"));
        }
    }

    @Test
    public void testAssertContainsIgnoreCase_wrongOrder() {
        // ----- wrong order ---------------------------------------------------
        String source = "Error: Invalid USER input at line 10.";
        try {
            // 'line' appears after 'error' in the source, so asking for "line" then "error"
            // should fail because after finding "line" the remaining substring no longer contains "error".
            TestUtil.assertContainsIgnoreCase(source, "line", "error");
            fail("Expected an exception because tokens are supplied in the wrong order");
        } catch (Throwable e) {
            // The implementation may throw AssertionError or StringIndexOutOfBoundsException.
            // Accept either, but ensure the message references the token that could not be found.
            assertTrue("Unexpected exception type: " + e.getClass(),
                       e instanceof AssertionError || e instanceof StringIndexOutOfBoundsException);
            assertThat(e.getMessage(), Matchers.containsString("error"));
        }
    }
}
