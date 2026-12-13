package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveSet_contains_5_SBDTest {

    @Test
    public void testContains() {
        // Basic case‑insensitive behavior with String elements
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.add("Hello");
        set.add("World");
        set.add("TeSt");

        // Same letters, different case → should be found
        assertTrue("contains should be case‑insensitive for 'hello'", set.contains("hello"));
        assertTrue("contains should be case‑insensitive for 'HELLO'", set.contains("HELLO"));
        assertTrue("contains should be case‑insensitive for 'world'", set.contains("world"));
        assertTrue("contains should be case‑insensitive for 'TEST'", set.contains("TEST"));

        // Element not present
        assertFalse("contains should return false for absent element", set.contains("Absent"));

        // Null handling – not present unless added
        assertFalse("contains should return false for null when not added", set.contains(null));
        set.add(null);
        assertTrue("contains should return true for null after it is added", set.contains(null));

        // Non‑String elements: use a raw set to avoid generic type restrictions
        @SuppressWarnings("unchecked")
        CaseInsensitiveSet rawSet = new CaseInsensitiveSet();
        rawSet.add(42);
        rawSet.add(3.14);
        assertTrue("contains should work for Integer element", rawSet.contains(42));
        assertTrue("contains should work for Double element", rawSet.contains(3.14));
        assertFalse("contains should return false for an element not added", rawSet.contains(99));
    }
}
