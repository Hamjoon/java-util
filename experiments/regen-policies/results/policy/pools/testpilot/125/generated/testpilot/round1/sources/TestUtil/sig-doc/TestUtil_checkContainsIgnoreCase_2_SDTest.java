package com.cedarsoftware.util;

import com.cedarsoftware.util.TestUtil;
import org.junit.Test;
import static org.junit.Assert.*;

public class TestUtil_checkContainsIgnoreCase_2_SDTest {

    @Test
    public void testCheckContainsIgnoreCase() {
        // Basic positive case – tokens appear in order, case‑insensitive
        String source = "Error: File not found in directory /tmp";
        assertTrue("All tokens should be found in order ignoring case",
                TestUtil.checkContainsIgnoreCase(source,
                        "error", "file", "NOT", "dir"));

        // Negative case – same tokens but wrong order
        assertFalse("Tokens in wrong order must cause failure",
                TestUtil.checkContainsIgnoreCase(source,
                        "file", "error"));

        // Negative case – missing token
        assertFalse("Missing token must cause failure",
                TestUtil.checkContainsIgnoreCase(source,
                        "error", "missingToken"));

        // Edge case – empty 'contains' array should return true (nothing to check)
        assertTrue("Empty contains array should return true",
                TestUtil.checkContainsIgnoreCase(source));

        // Edge case – source is null – should safely return false for any non‑empty contains
        assertFalse("Null source with non‑empty contains should return false",
                TestUtil.checkContainsIgnoreCase(null, "anything"));
    }
}
