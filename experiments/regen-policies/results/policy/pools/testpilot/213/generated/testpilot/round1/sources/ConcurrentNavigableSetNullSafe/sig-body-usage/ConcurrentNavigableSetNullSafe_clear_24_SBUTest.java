package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ConcurrentNavigableSetNullSafe_clear_24_SBUTest {

    @Test
    public void testClear() {
        // Create a new instance (default constructor is expected to initialise an empty set)
        ConcurrentNavigableSetNullSafe<Integer> set = new ConcurrentNavigableSetNullSafe<>();

        // Verify that the set starts empty
        assertTrue("Set should be empty initially", set.isEmpty());
        assertEquals("Initial size should be 0", 0, set.size());

        // Populate the set with a few elements
        assertTrue(set.add(10));
        assertTrue(set.add(20));
        assertTrue(set.add(30));

        // Verify that elements were added correctly
        assertThat(set, containsInAnyOrder(10, 20, 30));
        assertEquals("Size after adds should be 3", 3, set.size());
        assertFalse("Set should not be empty after adds", set.isEmpty());

        // Call clear() and verify the set is empty again
        set.clear();

        assertTrue("Set should be empty after clear()", set.isEmpty());
        assertEquals("Size after clear() should be 0", 0, set.size());

        // Ensure that clear on an already empty set does not throw and leaves it empty
        set.clear();
        assertTrue("Set should remain empty after second clear()", set.isEmpty());
        assertEquals("Size should still be 0 after second clear()", 0, set.size());

        // After clearing, the set should still accept new elements
        assertTrue(set.add(99));
        assertEquals("Size should be 1 after adding a new element post‑clear", 1, set.size());
        assertTrue("Set should contain the newly added element", set.contains(99));
    }
}
