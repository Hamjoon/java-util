package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentList_remove_20_SBTest {

    @Test
    public void testRemove() {
        // Create a list and populate it
        ConcurrentList<String> list = new ConcurrentList<>();
        assertTrue(list.add("alpha"));
        assertTrue(list.add("beta"));
        assertTrue(list.add("gamma"));
        assertEquals(3, list.size());

        // Remove an existing element
        assertTrue("remove should return true for existing element", list.remove("beta"));
        assertEquals("size should decrease after removal", 2, list.size());
        assertFalse("removed element should no longer be present", list.contains("beta"));

        // Attempt to remove a non‑existent element
        assertFalse("remove should return false when element is absent", list.remove("delta"));
        assertEquals("size should stay unchanged when removal fails", 2, list.size());

        // Remove null element handling
        assertTrue(list.add(null));
        assertEquals(3, list.size());
        assertTrue("remove should succeed for null element", list.remove(null));
        assertEquals("size should decrease after removing null", 2, list.size());
        assertFalse("null should no longer be present", list.contains(null));

        // Remove from an empty list
        list.clear();
        assertEquals(0, list.size());
        assertFalse("remove on empty list should return false", list.remove("any"));
    }
}
