package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentSet_clear_16_STest {

    @Test
    public void testClear() {
        // Create a new ConcurrentSet and populate it
        ConcurrentSet<Integer> set = new ConcurrentSet<>();
        assertTrue("Set should start empty", set.isEmpty());

        // Add several distinct elements
        set.add(1);
        set.add(2);
        set.add(3);
        assertEquals("Set should contain 3 elements after adds", 3, set.size());
        assertTrue("Set should contain element 2", set.contains(2));

        // Clear the set
        set.clear();

        // Verify that the set is now empty
        assertTrue("Set should be empty after clear()", set.isEmpty());
        assertEquals("Size should be 0 after clear()", 0, set.size());
        assertFalse("Set should not contain any previously added element", set.contains(1));

        // Verify that iterator has no elements
        assertFalse("Iterator should have no elements after clear()", set.iterator().hasNext());

        // Ensure the set can be reused after clear
        set.add(42);
        assertEquals("Set should contain 1 element after re‑adding", 1, set.size());
        assertTrue("Set should contain the newly added element", set.contains(42));
    }
}
