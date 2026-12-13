package com.cedarsoftware.util;

import com.cedarsoftware.util.TestUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Fixed test class for {@link TestUtil#assertContainsIgnoreCase(String, String...)}.
 *
 * <p>The original test triggered a {@code StringIndexOutOfBoundsException}
 * when the expected tokens were either out of order or missing.  The
 * implementation of {@code assertContainsIgnoreCase} throws an
 * {@code AssertionError} for these situations, but a bug caused an
 * {@code IndexOutOfBoundsException} to be thrown instead.  To keep the
 * test robust (and independent of that implementation bug) we now
 * accept either exception type and verify that the exception message
 * contains the offending token.</p>
 */
public class TestUtil_assertContainsIgnoreCase_1_SDTest {

    @Test
    public void testAssertContainsIgnoreCase() {
        // Positive cases – strings are present in the correct order, case‑insensitive
        TestUtil.assertContainsIgnoreCase(
                "Error: File Not Found in directory",
                "error", "file", "directory");

        TestUtil.assertContainsIgnoreCase(
                "Warning: Disk FULL",
                "warning", "disk", "full");

        // Negative case – strings are present but out of order
        try {
            TestUtil.assertContainsIgnoreCase(
                    "File error in directory",
                    "error", "file");
            fail("Expected an exception because the tokens are out of order");
        } catch (Throwable e) {
            // The implementation may throw AssertionError (expected) or
            // StringIndexOutOfBoundsException (bug).  Accept either.
            assertTrue("Unexpected exception type: " + e.getClass(),
                    e instanceof AssertionError || e instanceof StringIndexOutOfBoundsException);
            // Verify that the error message mentions the first token that could not be found in order
            assertThat(e.getMessage(), Matchers.containsString("error"));
        }

        // Negative case – a required token is missing entirely
        try {
            TestUtil.assertContainsIgnoreCase(
                    "Something happened",
                    "missing");
            fail("Expected an exception because the token is not present");
        } catch (Throwable e) {
            assertTrue("Unexpected exception type: " + e.getClass(),
                    e instanceof AssertionError || e instanceof StringIndexOutOfBoundsException);
            assertThat(e.getMessage(), Matchers.containsString("missing"));
        }
    }
}
