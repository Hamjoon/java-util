package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentList_remove_20_SUTest {

    @Test
    public void testRemove() {
        // Create a list and populate it with duplicate and distinct values
        ConcurrentList<String> list = new ConcurrentList<>();
        list.add("alpha");
        list.add("beta");
        list.add("gamma");
        list.add("beta"); // duplicate entry

        // Verify initial size and contents
        assertEquals(4, list.size());
        assertTrue(list.contains("alpha"));
        assertTrue(list.contains("beta"));
        assertTrue(list.contains("gamma"));

        // Remove an element that exists (first occurrence of "beta")
        boolean removed = list.remove("beta");
        assertTrue("remove should return true for existing element", removed);
        // After removal, size should decrease by one
        assertEquals(3, list.size());
        // The list should still contain the second "beta"
        assertTrue("list should still contain the second 'beta' after first removal", list.contains("beta"));
        // The first element should now be "alpha", second "gamma", third "beta"
        assertEquals("alpha", list.get(0));
        assertEquals("gamma", list.get(1));
        assertEquals("beta", list.get(2));

        // Remove a non‑existent element
        boolean notRemoved = list.remove("delta");
        assertFalse("remove should return false when element is not present", notRemoved);
        // Size must remain unchanged
        assertEquals(3, list.size());

        // Remove null (ConcurrentList permits nulls, similar to ArrayList)
        list.add(null);
        assertEquals(4, list.size());
        assertTrue(list.contains(null));
        assertTrue(list.remove(null));
        assertEquals(3, list.size());
        assertFalse(list.contains(null));

        // Remove the last remaining "beta"
        assertTrue(list.remove("beta"));
        assertEquals(2, list.size());
        assertFalse(list.contains("beta"));

        // Finally, clear the list and verify remove on empty list returns false
        list.clear();
        assertTrue(list.isEmpty());
        assertFalse(list.remove("alpha"));
    }
}
