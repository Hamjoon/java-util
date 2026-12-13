package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentList_remove_20_SUTest {

    @Test
    public void testRemove() {
        // Create a list and populate it with distinct values and a null
        ConcurrentList<Integer> list = new ConcurrentList<>();
        list.add(1);
        list.add(2);
        list.add(3);
        list.add(null); // include a null element to test null handling

        // Verify initial state
        assertEquals(4, list.size());
        assertTrue(list.contains(2));
        assertTrue(list.contains(null));

        // Remove an existing element (by value)
        boolean removed = list.remove(Integer.valueOf(2));
        assertTrue("remove(Object) should return true when element is present", removed);
        assertEquals(3, list.size());
        assertFalse("List should no longer contain the removed element", list.contains(2));
        // Ensure order of remaining elements is preserved
        assertEquals(Integer.valueOf(1), list.get(0));
        assertEquals(Integer.valueOf(3), list.get(1));
        assertNull("Null element should still be present at the end", list.get(2));

        // Attempt to remove a non‑existent element
        boolean notRemoved = list.remove(Integer.valueOf(99));
        assertFalse("remove(Object) should return false when element is absent", notRemoved);
        assertEquals("Size should remain unchanged after failed removal", 3, list.size());

        // Remove the null element
        boolean nullRemoved = list.remove(null);
        assertTrue("remove(Object) should return true when null element is present", nullRemoved);
        assertEquals(2, list.size());
        assertFalse("List should no longer contain null after removal", list.contains(null));
        // Final order check
        assertEquals(Integer.valueOf(1), list.get(0));
        assertEquals(Integer.valueOf(3), list.get(1));
    }
}
