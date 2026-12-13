package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class TestUtil_assertContainsIgnoreCase_1_SDTest {

    @Test
    public void testAssertContainsIgnoreCase() {
        // Positive case – all tokens present in the correct order, case ignored
        TestUtil.assertContainsIgnoreCase(
                "Error: File not found in directory",
                "error", "FILE", "directory");

        // Negative case – a token is missing entirely
        try {
            TestUtil.assertContainsIgnoreCase(
                    "Error: File not found in directory",
                    "missing");
            fail("Expected AssertionError because a token is missing");
        } catch (AssertionError ignored) {
            // expected
        }
    }
}
