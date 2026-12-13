package com.cedarsoftware.util;

import com.cedarsoftware.util.TestUtil;
import org.junit.Test;
import static org.junit.Assert.*;

public class TestUtil_assertContainsIgnoreCase_1_SDTest {

    @Test
    public void testAssertContainsIgnoreCase() {
        // Positive case – strings are present in the correct order, case ignored
        String source1 = "Error: File not found in directory /tmp";
        TestUtil.assertContainsIgnoreCase(source1, "error", "FILE", "Tmp");

        // Another positive case – exact match with different case
        String source2 = "Hello World";
        TestUtil.assertContainsIgnoreCase(source2, "hello", "WORLD");

        // Negative case – strings are present but out of order, should throw AssertionError
        String source3 = "User login failed due to invalid password";
        try {
            TestUtil.assertContainsIgnoreCase(source3, "login", "user");
            fail("Expected AssertionError because the tokens are out of order");
        } catch (AssertionError e) {
            // Verify that the error message mentions the missing/incorrect order token
            assertTrue(e.getMessage().toLowerCase().contains("user"));
        }

        // Negative case – a token is missing entirely, should also throw AssertionError
        String source4 = "Database connection established";
        try {
            TestUtil.assertContainsIgnoreCase(source4, "connection", "timeout");
            fail("Expected AssertionError because 'timeout' token is missing");
        } catch (AssertionError e) {
            assertTrue(e.getMessage().toLowerCase().contains("timeout"));
        }
    }
}
