package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentSet_remove_12_SBTest {

    @Test
    public void testRemove() {
        // Create a ConcurrentSet and populate it with a mix of values, including null
        ConcurrentSet<String> set = new ConcurrentSet<>();
        assertTrue(set.add("alpha"));
        assertTrue(set.add("beta"));
        assertTrue(set.add(null));

        // Verify initial size
        assertEquals(3, set.size());

        // Removing an existing element should return true and shrink the set
        assertTrue(set.remove("alpha"));
        assertEquals(2, set.size());
        assertFalse(set.contains("alpha"));

        // Removing a non‑existent element should return false and leave the set unchanged
        assertFalse(set.remove("gamma"));
        assertEquals(2, set.size());

        // Removing null (which was added) should succeed
        assertTrue(set.remove(null));
        assertEquals(1, set.size());
        assertFalse(set.contains(null));

        // Subsequent removal of the same null should now fail
        assertFalse(set.remove(null));
        assertEquals(1, set.size());

        // Finally, remove the remaining element and verify the set is empty
        assertTrue(set.remove("beta"));
        assertEquals(0, set.size());
        assertTrue(set.isEmpty());
    }
}
