package com.cedarsoftware.util;

import com.cedarsoftware.util.Sealable;
import org.junit.Test;

import static org.junit.Assert.*;

public class SealableList_clear_23_STest {

    @Test
    public void testClear() {
        // Create a SealableList and populate it
        SealableList<Integer> list = new SealableList<Integer>();
        list.add(1);
        list.add(2);
        list.add(3);

        // Verify the list is populated
        assertEquals("List should contain three elements before clear", 3, list.size());
        assertFalse("List should not be empty before clear", list.isEmpty());

        // Clear the list and verify it is empty
        list.clear();
        assertEquals("List should be empty after clear", 0, list.size());
        assertTrue("List should report empty after clear", list.isEmpty());

        // Re‑populate, seal the list and verify clear throws when sealed
        list.add(4);
        list.add(5);

        // Seal the list via the Sealable interface
        ((Sealable) list).seal();

        try {
            list.clear();
            fail("Expected IllegalStateException when clearing a sealed list");
        } catch (IllegalStateException expected) {
            // Expected exception – list is sealed and cannot be modified
        }
    }
}
