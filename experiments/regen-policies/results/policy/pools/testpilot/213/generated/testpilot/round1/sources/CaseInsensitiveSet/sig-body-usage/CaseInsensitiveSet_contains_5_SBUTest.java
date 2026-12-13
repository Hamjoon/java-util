package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveSet_contains_5_SBUTest {

    @Test
    public void testContains() {
        // Create a case‑insensitive set and populate it
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.add("Hello");
        set.add(null);

        // Exact match should be found
        assertTrue(set.contains("Hello"));

        // Different capitalisations must be considered equal
        assertTrue(set.contains("hello"));
        assertTrue(set.contains("HeLLo"));
        assertTrue(set.contains("HELLO"));

        // Null values are supported
        assertTrue(set.contains(null));

        // Values that were never added must not be reported as present
        assertFalse(set.contains("World"));
        assertFalse(set.contains("hello world"));

        // A non‑String object should never match a String entry
        assertFalse(set.contains(123));
    }
}
