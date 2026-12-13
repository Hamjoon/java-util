package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentSet_remove_12_SUTest {

    @Test
    public void testRemove() {
        // Arrange: create a set and populate it with known elements
        ConcurrentSet<String> set = new ConcurrentSet<>();
        assertTrue("Pre‑condition: set should be empty", set.isEmpty());

        set.add("alpha");
        set.add("beta");
        set.add("gamma");

        // Act & Assert: remove an existing element
        assertTrue("remove should return true for an element that exists", set.remove("beta"));
        assertFalse("set should no longer contain the removed element", set.contains("beta"));
        assertEquals("size should decrease by one after successful removal", 2, set.size());

        // Act & Assert: attempt to remove a non‑existent element
        assertFalse("remove should return false when the element is not present", set.remove("delta"));
        assertEquals("size should remain unchanged after failed removal", 2, set.size());

        // Act & Assert: remove another existing element
        assertTrue("remove should return true for another existing element", set.remove("alpha"));
        assertFalse("set should no longer contain the removed element", set.contains("alpha"));
        assertEquals("size should now be 1", 1, set.size());

        // Act & Assert: remove the last element, leaving the set empty
        assertTrue("remove should return true for the last element", set.remove("gamma"));
        assertTrue("set should be empty after removing all elements", set.isEmpty());
    }
}
