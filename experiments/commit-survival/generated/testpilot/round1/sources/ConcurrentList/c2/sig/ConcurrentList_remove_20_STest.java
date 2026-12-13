package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentList_remove_20_STest {

    @Test
    public void testRemove() {
        // Create a list and populate it
        ConcurrentList<String> list = new ConcurrentList<>();
        list.add("a");
        list.add("b");
        list.add("c");

        // Remove an element that exists
        boolean removed = list.remove("b");
        assertTrue("Existing element should be removed", removed);
        assertEquals("Size should shrink after removal", 2, list.size());
        assertFalse("Removed element must no longer be present", list.contains("b"));

        // Attempt to remove an element that does not exist
        boolean notRemoved = list.remove("x");
        assertFalse("Non‑existent element removal should return false", notRemoved);
        assertEquals("Size must stay unchanged after failed removal", 2, list.size());

        // Add a null element and then remove it
        list.add(null);
        assertEquals("Size after adding null", 3, list.size());
        boolean nullRemoved = list.remove(null);
        assertTrue("Null element should be removable", nullRemoved);
        assertEquals("Size after removing null", 2, list.size());

        // Verify the remaining order is unchanged
        assertEquals("First element should still be 'a'", "a", list.get(0));
        assertEquals("Second element should still be 'c'", "c", list.get(1));
    }
}
