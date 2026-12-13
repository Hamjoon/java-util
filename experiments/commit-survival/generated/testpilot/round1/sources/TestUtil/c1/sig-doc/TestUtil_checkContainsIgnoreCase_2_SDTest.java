package com.cedarsoftware.util;

import com.cedarsoftware.util.TestUtil;
import org.junit.Test;
import static org.junit.Assert.*;

public class TestUtil_checkContainsIgnoreCase_2_SDTest {

    @Test
    public void testCheckContainsIgnoreCase() {
        // A source string that contains several tokens in a specific order.
        String source = "Error: Invalid user ID 12345, please try again.";

        // Positive case – all tokens are present, order is correct, case is ignored.
        assertTrue(TestUtil.checkContainsIgnoreCase(source,
                "invalid",          // lower‑case token
                "USER",             // upper‑case token
                "12345"));          // numeric token

        // Negative case – tokens are present but the order is wrong.
        assertFalse(TestUtil.checkContainsIgnoreCase(source,
                "12345",
                "invalid"));

        // Negative case – one of the required tokens is missing.
        assertFalse(TestUtil.checkContainsIgnoreCase(source,
                "invalid",
                "missingToken"));

        // Edge case – no tokens to check; should trivially succeed.
        assertTrue(TestUtil.checkContainsIgnoreCase(source));

        // Positive case – tokens are separated by other text but still appear in order.
        assertTrue(TestUtil.checkContainsIgnoreCase(source,
                "error",            // appears at the very start
                "12345"));          // appears later
    }
}
