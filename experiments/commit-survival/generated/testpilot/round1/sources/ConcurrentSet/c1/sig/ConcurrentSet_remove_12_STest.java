package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentSet_remove_12_STest {

    @Test
    public void testRemove() {
        // Create a new ConcurrentSet and populate it
        ConcurrentSet<String> set = new ConcurrentSet<>();
        assertTrue(set.add("alpha"));
        assertTrue(set.add("beta"));
        assertTrue(set.add("gamma"));

        // Remove an element that is present
        assertTrue("Removing an existing element should return true", set.remove("beta"));
        assertFalse("Set should no longer contain the removed element", set.contains("beta"));
        assertEquals("Size should decrease after successful removal", 2, set.size());

        // Attempt to remove an element that is not present
        assertFalse("Removing a non‑existent element should return false", set.remove("delta"));
        assertEquals("Size should remain unchanged after failed removal", 2, set.size());

        // Attempt to remove null (ConcurrentSet does not allow null elements)
        assertFalse("Removing null should return false", set.remove(null));
        assertEquals("Size should remain unchanged after null removal attempt", 2, set.size());
    }
}
