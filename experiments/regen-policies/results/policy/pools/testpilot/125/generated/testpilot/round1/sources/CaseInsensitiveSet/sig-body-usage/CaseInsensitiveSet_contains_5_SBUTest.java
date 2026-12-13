package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveSet_contains_5_SBUTest {

    @Test
    public void testContains() {
        // Create a case‑insensitive set and populate it
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.add("Apple");
        set.add("Banana");
        set.add(null);               // verify null handling

        // Direct matches – should be true
        assertTrue("Set should contain \"Apple\" (exact case)", set.contains("Apple"));
        assertTrue("Set should contain \"Banana\" (exact case)", set.contains("Banana"));
        assertTrue("Set should contain null", set.contains(null));

        // Different case – should still be true because the set is case‑insensitive
        assertTrue("Set should contain \"apple\" (different case)", set.contains("apple"));
        assertTrue("Set should contain \"BANANA\" (different case)", set.contains("BANANA"));

        // Mixed case with extra whitespace – whitespace is not ignored, so should be false
        assertFalse("Set should not contain \" apple \" (extra spaces)", set.contains(" apple "));

        // Absent element – should be false
        assertFalse("Set should not contain \"Cherry\"", set.contains("Cherry"));

        // Non‑String object – should be false (the set only stores strings)
        assertFalse("Set should not contain an Integer", set.contains(123));
    }
}
