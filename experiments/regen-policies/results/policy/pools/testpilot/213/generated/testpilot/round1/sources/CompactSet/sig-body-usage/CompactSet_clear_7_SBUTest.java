package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactSet;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Iterator;

public class CompactSet_clear_7_SBUTest {

    @Test
    public void testClear() {
        // Create a CompactSet and populate it
        CompactSet<Integer> set = new CompactSet<>();
        assertTrue("Set should start empty", set.isEmpty());

        set.add(1);
        set.add(2);
        set.add(3);
        assertEquals("Set should contain three elements", 3, set.size());
        assertTrue("Set should contain 2", set.contains(2));

        // Clear the set
        set.clear();

        // Verify that the set is now empty
        assertTrue("Set should be empty after clear()", set.isEmpty());
        assertEquals("Size should be zero after clear()", 0, set.size());
        assertFalse("Set should not contain any previous element", set.contains(1));

        // Verify that iterator has no elements
        Iterator<Integer> it = set.iterator();
        assertFalse("Iterator should have no next element after clear()", it.hasNext());

        // Verify that the set can be reused after clear
        set.add(42);
        assertEquals("Size should be one after adding a new element", 1, set.size());
        assertTrue("Set should contain the newly added element", set.contains(42));
    }
}
