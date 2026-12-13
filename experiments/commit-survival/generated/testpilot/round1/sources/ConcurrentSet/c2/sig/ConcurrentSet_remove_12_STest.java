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

        // Verify initial size
        assertEquals(3, set.size());

        // Remove an element that exists
        assertTrue(set.remove("beta"));
        // The element should no longer be present
        assertFalse(set.contains("beta"));
        // Size should have decreased
        assertEquals(2, set.size());

        // Attempt to remove an element that does not exist
        assertFalse(set.remove("delta"));
        // Size must remain unchanged
        assertEquals(2, set.size());

        // Attempt to remove null (ConcurrentSet does not allow null elements)
        assertFalse(set.remove(null));
        assertEquals(2, set.size());

        // Remove the remaining elements
        assertTrue(set.remove("alpha"));
        assertTrue(set.remove("gamma"));
        // The set should now be empty
        assertTrue(set.isEmpty());
        assertEquals(0, set.size());
    }
}
