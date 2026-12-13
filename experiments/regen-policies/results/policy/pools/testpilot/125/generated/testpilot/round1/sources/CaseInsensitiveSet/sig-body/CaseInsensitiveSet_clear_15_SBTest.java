package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveSet_clear_15_SBTest {

    @Test
    public void testClear() {
        // Create a set and add a few elements (case‑insensitive)
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.add("One");
        set.add("Two");
        set.add("THREE");

        // Verify the set contains the elements and size is correct
        assertEquals("Initial size should be 3", 3, set.size());
        assertTrue("Set should contain 'one' (case‑insensitive)", set.contains("one"));
        assertTrue("Set should contain 'two' (case‑insensitive)", set.contains("TWO"));
        assertTrue("Set should contain 'three' (case‑insensitive)", set.contains("three"));

        // Clear the set
        set.clear();

        // After clear the set must be empty
        assertEquals("Size after clear should be 0", 0, set.size());
        assertTrue("Set should be empty after clear", set.isEmpty());
        assertFalse("Set should not contain any previous element after clear", set.contains("one"));
        assertFalse("Set should not contain any previous element after clear", set.contains("two"));
        assertFalse("Set should not contain any previous element after clear", set.contains("three"));

        // Adding after clear should work normally
        set.add("Four");
        assertEquals("Size after adding one element should be 1", 1, set.size());
        assertTrue("Set should contain the newly added element (case‑insensitive)", set.contains("four"));

        // Clear an already empty set – should not throw and remain empty
        CaseInsensitiveSet<String> emptySet = new CaseInsensitiveSet<>();
        emptySet.clear();
        assertTrue("Clearing an already empty set should keep it empty", emptySet.isEmpty());
        assertEquals("Size of an already empty set should remain 0", 0, emptySet.size());
    }
}
