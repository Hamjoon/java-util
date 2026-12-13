package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentList_remove_20_SBUTest {

    @Test
    public void testRemove() {
        // Create a list and populate it with distinct elements
        ConcurrentList<String> list = new ConcurrentList<>();
        list.add("alpha");
        list.add("beta");
        list.add("gamma");

        // Verify initial size and contents
        assertEquals(3, list.size());
        assertTrue(list.contains("alpha"));
        assertTrue(list.contains("beta"));
        assertTrue(list.contains("gamma"));

        // Remove an existing element – should return true and shrink the list
        boolean removedBeta = list.remove("beta");
        assertTrue("remove(Object) should return true when element is present", removedBeta);
        assertEquals(2, list.size());
        assertFalse("List should no longer contain the removed element", list.contains("beta"));
        // Ensure other elements are untouched and order is preserved
        assertEquals("alpha", list.get(0));
        assertEquals("gamma", list.get(1));

        // Attempt to remove a non‑existent element – should return false and leave list unchanged
        boolean removedDelta = list.remove("delta");
        assertFalse("remove(Object) should return false when element is absent", removedDelta);
        assertEquals("Size should remain unchanged after failed removal", 2, list.size());

        // Remove null when list does not contain null – should return false
        boolean removedNull = list.remove(null);
        assertFalse("remove(null) should return false when null is not present", removedNull);
        assertEquals(2, list.size());

        // Add a null element and then remove it – should succeed
        list.add(null);
        assertEquals(3, list.size());
        assertTrue(list.contains(null));
        assertTrue("remove(null) should return true when null is present", list.remove(null));
        assertEquals(2, list.size());
        assertFalse("List should no longer contain null after removal", list.contains(null));
    }
}
