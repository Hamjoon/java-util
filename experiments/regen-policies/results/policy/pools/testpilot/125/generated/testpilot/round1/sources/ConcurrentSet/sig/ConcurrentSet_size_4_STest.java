package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentSet;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class ConcurrentSet_size_4_STest {

    @Test
    public void testSize() {
        // Create an empty ConcurrentSet
        ConcurrentSet<String> set = new ConcurrentSet<>();

        // Initially the size should be zero
        assertEquals("Empty set should have size 0", 0, set.size());

        // Add a few distinct elements
        assertTrue(set.add("alpha"));
        assertTrue(set.add("beta"));
        assertTrue(set.add("gamma"));

        // Size should now reflect the three added elements
        assertEquals("Set should have size 3 after adding three distinct elements", 3, set.size());

        // Adding a duplicate element must not change the size
        assertFalse(set.add("alpha"));
        assertEquals("Set size should remain 3 after attempting to add a duplicate", 3, set.size());

        // Remove an element and verify size decreases
        assertTrue(set.remove("beta"));
        assertEquals("Set should have size 2 after removing one element", 2, set.size());

        // Removing a non‑existent element must not affect size
        assertFalse(set.remove("delta"));
        assertEquals("Set size should stay 2 after trying to remove a non‑existent element", 2, set.size());

        // Clear the set and verify size returns to zero
        set.clear();
        assertEquals("Set should be empty after clear()", 0, set.size());
    }
}
