package com.cedarsoftware.util;

import com.cedarsoftware.util.TestUtil;
import org.junit.Test;
import static org.junit.Assert.*;

public class TestUtil_checkContainsIgnoreCase_2_SBTest {

    @Test
    public void testCheckContainsIgnoreCase() {
        // Basic positive case – substrings appear in order, case‑insensitive
        assertTrue(TestUtil.checkContainsIgnoreCase("HelloWorld", "hello", "WORLD"));

        // Substrings appear but in the wrong order – should be false
        assertFalse(TestUtil.checkContainsIgnoreCase("HelloWorld", "world", "hello"));

        // One of the substrings is missing – should be false
        assertFalse(TestUtil.checkContainsIgnoreCase("HelloWorld", "hello", "planet"));

        // Empty var‑args – method should return true (nothing to check)
        assertTrue(TestUtil.checkContainsIgnoreCase("AnythingGoes"));

        // Empty source with empty var‑args – also true
        assertTrue(TestUtil.checkContainsIgnoreCase("", new String[0]));

        // Empty source with a non‑empty var‑args – false because nothing can be found
        assertFalse(TestUtil.checkContainsIgnoreCase("", "nonempty"));

        // Overlapping substrings are allowed – method continues from the found index
        assertTrue(TestUtil.checkContainsIgnoreCase("ababa", "aba", "ba"));
    }
}
