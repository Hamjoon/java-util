package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentList_remove_20_SBTest {

    @Test
    public void testRemove() {
        // Create a fresh ConcurrentList and populate it
        ConcurrentList<Integer> list = new ConcurrentList<>();
        assertTrue(list.isEmpty());

        // Add a few distinct elements and a null element
        assertTrue(list.add(1));
        assertTrue(list.add(2));
        assertTrue(list.add(3));
        assertTrue(list.add(null));

        // Verify initial size and contents
        assertEquals(4, list.size());
        assertTrue(list.contains(1));
        assertTrue(list.contains(2));
        assertTrue(list.contains(3));
        assertTrue(list.contains(null));

        // Remove an existing non‑null element
        assertTrue("Removing existing element should return true", list.remove(Integer.valueOf(2)));
        assertFalse("Element 2 should no longer be present", list.contains(2));
        assertEquals("Size should decrease after successful removal", 3, list.size());

        // Attempt to remove a non‑existent element
        assertFalse("Removing absent element should return false", list.remove(Integer.valueOf(99)));
        assertEquals("Size must stay unchanged after failed removal", 3, list.size());

        // Remove the null element
        assertTrue("Removing null element should return true", list.remove(null));
        assertFalse("Null should no longer be present", list.contains(null));
        assertEquals("Size should reflect removal of null", 2, list.size());

        // Finally, clear the list and verify it is empty
        list.clear();
        assertTrue("List should be empty after clear()", list.isEmpty());
    }
}
