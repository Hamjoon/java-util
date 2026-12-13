package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveSet_contains_5_SUTest {

    @Test
    public void testContains() {
        // Create a case‑insensitive set and populate it
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.add("Hello");
        set.add("World");
        set.add(null);

        // Positive checks – same case
        assertTrue("Set should contain \"Hello\" (exact case)", set.contains("Hello"));
        assertTrue("Set should contain \"World\" (exact case)", set.contains("World"));
        assertTrue("Set should contain null", set.contains(null));

        // Positive checks – different case
        assertTrue("Set should contain \"hello\" (different case)", set.contains("hello"));
        assertTrue("Set should contain \"WORLD\" (different case)", set.contains("WORLD"));
        assertTrue("Set should contain \"HeLLo\" (mixed case)", set.contains("HeLLo"));

        // Negative checks – absent values
        assertFalse("Set should not contain \"Goodbye\"", set.contains("Goodbye"));
        assertFalse("Set should not contain empty string", set.contains(""));
        assertFalse("Set should not contain an unrelated object", set.contains(123));

        // Ensure that contains does not modify the set
        assertEquals("Set size should remain unchanged after contains checks", 3, set.size());
    }
}
