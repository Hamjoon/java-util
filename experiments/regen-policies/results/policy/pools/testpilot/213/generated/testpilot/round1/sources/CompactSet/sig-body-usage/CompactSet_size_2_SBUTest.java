package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class CompactSet_size_2_SBUTest {

    @Test
    public void testSize() {
        // Create an empty CompactSet and verify initial size
        CompactSet<String> set = new CompactSet<>();
        assertEquals("Initial size should be 0", 0, set.size());

        // Add a single element and verify size increments
        set.add("alpha");
        assertEquals("Size should be 1 after adding one element", 1, set.size());

        // Add a second distinct element
        set.add("beta");
        assertEquals("Size should be 2 after adding a second distinct element", 2, set.size());

        // Adding a duplicate element must not change the size
        set.add("alpha");
        assertEquals("Size should remain 2 when adding a duplicate element", 2, set.size());

        // Remove an existing element and verify size decrements
        set.remove("beta");
        assertEquals("Size should be 1 after removing one element", 1, set.size());

        // Removing a non‑existent element must not affect the size
        set.remove("gamma");
        assertEquals("Size should stay 1 when removing a non‑existent element", 1, set.size());

        // Clear the set and verify size returns to zero
        set.clear();
        assertEquals("Size should be 0 after clear()", 0, set.size());

        // Adding null (if supported) should be counted as an element
        set.add(null);
        assertEquals("Size should be 1 after adding null", 1, set.size());

        // Adding another null should not increase size (set semantics)
        set.add(null);
        assertEquals("Size should remain 1 when adding duplicate null", 1, set.size());
    }
}
