package com.cedarsoftware.util;

import com.cedarsoftware.util.TestUtil;
import org.junit.Test;
import static org.junit.Assert.*;

public class TestUtil_checkContainsIgnoreCase_2_STest {

    @Test
    public void testCheckContainsIgnoreCase_PositiveNegativeAndEdgeCases() {
        // Positive case: source contains all substrings ignoring case
        String source = "The quick Brown Fox jumps over the lazy DOG";
        String[] containsAll = {"quick", "BROWN", "dog"};
        assertTrue("All substrings should be found ignoring case",
                TestUtil.checkContainsIgnoreCase(source, containsAll));

        // Negative case: one of the substrings is missing
        String[] containsMissing = {"quick", "cat"};
        assertFalse("Missing substring should cause a false result",
                TestUtil.checkContainsIgnoreCase(source, containsMissing));

        // Edge case: empty var‑args should return true (nothing to check)
        String[] empty = {};
        assertTrue("Empty contains array should return true",
                TestUtil.checkContainsIgnoreCase(source, empty));
    }

    @Test(expected = NullPointerException.class)
    public void testCheckContainsIgnoreCase_NullSourceThrows() {
        // The current implementation does not guard against a null source,
        // so we expect a NullPointerException.
        TestUtil.checkContainsIgnoreCase(null, "anything");
    }
}
