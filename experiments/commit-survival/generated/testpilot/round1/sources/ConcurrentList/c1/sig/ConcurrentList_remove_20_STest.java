package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentList_remove_20_STest {

    @Test
    public void testRemove() {
        // Create a ConcurrentList and populate it with a mixture of values, including null.
        ConcurrentList<String> list = new ConcurrentList<>();
        assertTrue(list.add("alpha"));
        assertTrue(list.add("beta"));
        assertTrue(list.add("gamma"));
        assertTrue(list.add(null));
        assertTrue(list.add("delta"));

        // Verify initial state.
        assertEquals(5, list.size());
        assertTrue(list.contains("beta"));
        assertTrue(list.contains(null));

        // Remove an existing element ("beta").
        boolean removedBeta = list.remove("beta");
        assertTrue("remove should return true for existing element", removedBeta);
        assertEquals(4, list.size());
        assertFalse("list should no longer contain the removed element", list.contains("beta"));

        // Remove null element.
        boolean removedNull = list.remove(null);
        assertTrue("remove should return true when removing null", removedNull);
        assertEquals(3, list.size());
        assertFalse("list should no longer contain null", list.contains(null));

        // Attempt to remove a non‑existent element.
        boolean removedNonExistent = list.remove("omega");
        assertFalse("remove should return false when element is absent", removedNonExistent);
        assertEquals("size should remain unchanged after failed removal", 3, list.size());

        // Ensure remaining elements are still in order.
        assertEquals("alpha", list.get(0));
        assertEquals("gamma", list.get(1));
        assertEquals("delta", list.get(2));
    }
}
