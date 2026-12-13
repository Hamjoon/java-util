package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentList_remove_20_STest {

    @Test
    public void testRemove() {
        // Create a ConcurrentList and populate it
        ConcurrentList<String> list = new ConcurrentList<>();
        list.add("a");
        list.add("b");
        list.add("c");

        // Remove an existing element and verify the result
        assertTrue("Should remove existing element 'b'", list.remove("b"));
        assertEquals("Size should be 2 after removal", 2, list.size());
        assertFalse("List should not contain 'b' after removal", list.contains("b"));

        // Attempt to remove a non‑existing element
        assertFalse("Removing non‑existing element should return false", list.remove("x"));

        // Add a null element and verify that it can be removed
        list.add(null);
        assertTrue("Should remove null element", list.remove(null));
        assertFalse("List should not contain null after removal", list.contains(null));

        // Verify the remaining elements are still present
        assertTrue("List should still contain 'a'", list.contains("a"));
        assertTrue("List should still contain 'c'", list.contains("c"));
    }
}
