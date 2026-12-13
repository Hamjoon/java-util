package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveSet_contains_5_STest {

    @Test
    public void testContains() {
        // Create a CaseInsensitiveSet and populate it with mixed‑case strings
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.add("Hello");
        set.add("World");
        set.add("TeStInG");   // mixed case entry

        // Positive cases – different capitalisations should be recognised
        assertTrue("Set should contain 'hello' (case‑insensitive)", set.contains("hello"));
        assertTrue("Set should contain 'WORLD' (case‑insensitive)", set.contains("WORLD"));
        assertTrue("Set should contain 'testing' (case‑insensitive)", set.contains("testing"));

        // Negative cases – strings not present should return false
        assertFalse("Set should not contain 'absent'", set.contains("absent"));
        assertFalse("Set should not contain empty string", set.contains(""));

        // Null handling – contains(null) should safely return false (no NPE)
        assertFalse("Set should not contain null", set.contains(null));

        // Non‑String objects – should return false because the set only stores strings
        assertFalse("Set should not contain an Integer", set.contains(42));
    }
}
