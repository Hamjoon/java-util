package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveSet_contains_5_SDUTest {

    @Test
    public void testContains() {
        // Create a case‑insensitive set and populate it with mixed‑case strings and a null value
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.add("Hello");
        set.add("World");
        set.add(null);

        // Positive checks – different capitalisations should be considered equal
        assertTrue("Set should contain \"hello\" (different case)", set.contains("hello"));
        assertTrue("Set should contain \"HELLO\" (different case)", set.contains("HELLO"));
        assertTrue("Set should contain \"World\" (exact case)", set.contains("World"));
        assertTrue("Set should contain \"wOrLd\" (different case)", set.contains("wOrLd"));

        // Null handling – the set contains a null element
        assertTrue("Set should contain null", set.contains(null));

        // Negative checks – strings not added should not be reported as present
        assertFalse("Set should not contain \"foo\"", set.contains("foo"));
        assertFalse("Set should not contain empty string", set.contains(""));

        // Non‑String objects – should always return false because the set only stores Strings
        assertFalse("Set should not contain an Integer", set.contains(123));
        assertFalse("Set should not contain a StringBuilder", set.contains(new StringBuilder("Hello")));

        // Verify that the original elements are still present (case‑insensitive check)
        assertTrue("Original element \"Hello\" should still be present", set.contains("Hello"));
        assertTrue("Original element \"World\" should still be present", set.contains("World"));
    }
}
