package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentSet_remove_12_STest {

    @Test
    public void testRemove() {
        // Create a new ConcurrentSet and populate it with distinct elements
        ConcurrentSet<String> set = new ConcurrentSet<>();
        assertTrue(set.add("alpha"));
        assertTrue(set.add("beta"));
        assertTrue(set.add("gamma"));

        // Verify initial size
        assertEquals(3, set.size());

        // Remove an existing element and verify the return value and state
        assertTrue("remove should return true for an existing element", set.remove("beta"));
        assertFalse("set should no longer contain the removed element", set.contains("beta"));
        assertEquals("size should decrease after removal", 2, set.size());

        // Ensure other elements are still present
        assertTrue(set.contains("alpha"));
        assertTrue(set.contains("gamma"));

        // Attempt to remove a non‑existent element and verify the return value
        assertFalse("remove should return false when element is not present", set.remove("delta"));
        assertEquals("size should remain unchanged after failed removal", 2, set.size());

        // Attempt to remove null (ConcurrentSet does not allow nulls, should return false)
        assertFalse("remove should return false for null when null is not present", set.remove(null));
        assertEquals("size should remain unchanged after null removal attempt", 2, set.size());
    }
}
