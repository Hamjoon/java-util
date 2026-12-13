package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class SealableSet_size_4_SBTest {

    @Test
    public void testSize() {
        // Create an empty SealableSet and verify its initial size is zero
        SealableSet<String> set = new SealableSet<String>();
        assertEquals("Initial size should be 0", 0, set.size());

        // Add two distinct elements and verify the size reflects the additions
        set.add("first");
        set.add("second");
        assertEquals("Size after adding two distinct elements should be 2", 2, set.size());

        // Adding a duplicate element must not change the size (Set semantics)
        set.add("first");
        assertEquals("Size should remain 2 after attempting to add a duplicate", 2, set.size());

        // Remove an element and verify the size decreases accordingly
        set.remove("second");
        assertEquals("Size should be 1 after removing one element", 1, set.size());

        // Clear the set and verify the size returns to zero
        set.clear();
        assertEquals("Size should be 0 after clearing the set", 0, set.size());
    }
}
