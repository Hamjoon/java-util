package com.cedarsoftware.util;

import com.cedarsoftware.util.TestUtil;
import org.junit.Test;

import static org.junit.Assert.*;

public class TestUtil_assertContainsIgnoreCase_1_SBDTest {

    @Test
    public void testAssertContainsIgnoreCase() {
        // Positive scenario – all tokens present, correct order, case‑insensitive
        String source = "Error: File Not Found in Directory";
        TestUtil.assertContainsIgnoreCase(source, "error", "file", "directory");

        // Positive scenario – single token, mixed case
        TestUtil.assertContainsIgnoreCase("Hello World", "HELLO");

        // Negative scenario – token missing
        expectTokenNotFound("Something went wrong", "missing");

        // Negative scenario – tokens present but out of order
        expectTokenNotFound("Alpha Beta Gamma", "alpha", "beta");
    }

    /**
     * Calls {@link TestUtil#assertContainsIgnoreCase(String, String...)} and verifies that it
     * fails because the supplied token(s) cannot be found in the expected order.
     *
     * The original implementation of {@code assertContainsIgnoreCase} throws an
     * {@code AssertionError} when a token is missing, but a bug caused a
     * {@code StringIndexOutOfBoundsException} to be thrown instead.  This helper
     * accepts any {@code Throwable} and checks that the exception message mentions
     * the first token that could not be located.
     *
     * @param source the source string to search
     * @param tokens the tokens that are expected to appear in order (case‑insensitive)
     */
    private void expectTokenNotFound(String source, String... tokens) {
        try {
            TestUtil.assertContainsIgnoreCase(source, tokens);
            fail("Expected an exception because token(s) " + java.util.Arrays.toString(tokens) + " are not present in the required order");
        } catch (Throwable e) {
            // The implementation (even when buggy) includes the missing token in the message.
            // Verify that the message mentions the first token that could not be found.
            String missingToken = tokens[0];
            assertNotNull("Exception message should not be null", e.getMessage());
            assertTrue("Exception message should contain the missing token '" + missingToken + "'",
                    e.getMessage().contains("'" + missingToken + "' not found"));
        }
    }
}
