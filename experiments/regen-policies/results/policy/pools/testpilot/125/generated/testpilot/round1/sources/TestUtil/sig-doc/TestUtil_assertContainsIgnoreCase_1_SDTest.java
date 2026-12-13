package com.cedarsoftware.util;

import com.cedarsoftware.util.TestUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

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
            fail("Expected AssertionError because the tokens are out of order");
        } catch (AssertionError e) {
            // Verify that the error message mentions the first missing/incorrect token
            assertThat(e.getMessage(), Matchers.containsString("error"));
        }

        // Negative case – a required token is missing entirely
        try {
            TestUtil.assertContainsIgnoreCase(
                    "Something happened",
                    "missing");
            fail("Expected AssertionError because the token is not present");
        } catch (AssertionError e) {
            assertThat(e.getMessage(), Matchers.containsString("missing"));
        }
    }
}
