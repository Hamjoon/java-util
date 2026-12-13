package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Iterator;

public class ConcurrentSet_clear_16_STest {

    @Test
    public void testClear() {
        // Create a ConcurrentSet and populate it with several elements
        ConcurrentSet<Integer> set = new ConcurrentSet<>();
        assertTrue("Set should be empty initially", set.isEmpty());
        assertEquals("Initial size should be 0", 0, set.size());

        // Add elements
        set.add(1);
        set.add(2);
        set.add(3);
        assertFalse("Set should not be empty after adds", set.isEmpty());
        assertEquals("Size should reflect added elements", 3, set.size());

        // Verify that the elements are present
        assertTrue(set.contains(1));
        assertTrue(set.contains(2));
        assertTrue(set.contains(3));

        // Clear the set
        set.clear();

        // After clear, the set must be empty and size zero
        assertTrue("Set should be empty after clear", set.isEmpty());
        assertEquals("Size should be 0 after clear", 0, set.size());

        // Iterator should have no elements
        Iterator<Integer> it = set.iterator();
        assertFalse("Iterator should have no elements after clear", it.hasNext());

        // Adding new elements after clear should work normally
        set.add(42);
        assertEquals("Size should be 1 after adding post‑clear element", 1, set.size());
        assertTrue("Set should contain the newly added element", set.contains(42));

        // Clear an already empty set – should remain empty without error
        set.clear();
        assertTrue("Set should still be empty after second clear", set.isEmpty());
        assertEquals("Size should remain 0 after second clear", 0, set.size());
    }
}
