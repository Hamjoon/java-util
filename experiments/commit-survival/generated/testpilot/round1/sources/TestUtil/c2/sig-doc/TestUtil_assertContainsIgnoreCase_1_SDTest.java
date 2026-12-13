package com.cedarsoftware.util;

import com.cedarsoftware.util.TestUtil;
import org.junit.Test;
import static org.junit.Assert.*;

public class TestUtil_assertContainsIgnoreCase_1_SDTest {

    @Test
    public void testAssertContainsIgnoreCase() {
        // Positive case – all tokens present in the correct order, case ignored
        TestUtil.assertContainsIgnoreCase(
                "Error: File not found in directory",
                "error", "FILE", "directory");

        // Negative case – tokens are present but in the wrong order
        try {
            TestUtil.assertContainsIgnoreCase(
                    "Error: File not found in directory",
                    "directory", "error");
            fail("Expected AssertionError because tokens are out of order");
        } catch (AssertionError ignored) {
            // expected
        }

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
