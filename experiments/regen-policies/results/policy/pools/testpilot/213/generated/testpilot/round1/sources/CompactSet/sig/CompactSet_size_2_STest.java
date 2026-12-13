package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class CompactSet_size_2_STest {

    @Test
    public void testSize() {
        // Verify that a newly created CompactSet reports size 0
        CompactSet<String> set = new CompactSet<>();
        assertEquals("Empty set should have size 0", 0, set.size());

        // Add distinct elements and verify size increments correctly
        set.add("alpha");
        set.add("beta");
        assertEquals("Set should contain 2 distinct elements", 2, set.size());

        // Adding a duplicate element must not change the size
        set.add("alpha");
        assertEquals("Adding a duplicate should not increase size", 2, set.size());

        // Removing an element should decrement the size
        set.remove("beta");
        assertEquals("After removal, size should be 1", 1, set.size());

        // Removing a non‑existent element must leave size unchanged
        set.remove("gamma");
        assertEquals("Removing non‑existent element should not change size", 1, set.size());

        // Clear the set and verify size returns to 0
        set.clear();
        assertEquals("After clear, size should be 0", 0, set.size());
    }
}
