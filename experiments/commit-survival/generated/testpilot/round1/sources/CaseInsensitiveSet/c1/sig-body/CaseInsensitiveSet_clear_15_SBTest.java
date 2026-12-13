package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveSet_clear_15_SBTest {

    @Test
    public void testClear() {
        // Create a set and add a few case‑variant strings
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.add("One");
        set.add("Two");
        set.add("THREE");

        // Verify the set contains the elements (case‑insensitively) and size is correct
        assertEquals("Set should contain 3 elements before clear", 3, set.size());
        assertTrue(set.contains("one"));
        assertTrue(set.contains("TWO"));
        assertTrue(set.contains("three"));

        // Clear the set
        set.clear();

        // After clear the set must be empty
        assertEquals("Set should be empty after clear", 0, set.size());
        assertFalse(set.contains("one"));
        assertFalse(set.contains("two"));
        assertFalse(set.contains("three"));
        assertTrue("Iterator should have no elements after clear", !set.iterator().hasNext());

        // Adding new elements after clear should work normally
        set.add("Four");
        assertEquals("Set should contain 1 element after adding post‑clear", 1, set.size());
        assertTrue(set.contains("FOUR"));
    }
}
