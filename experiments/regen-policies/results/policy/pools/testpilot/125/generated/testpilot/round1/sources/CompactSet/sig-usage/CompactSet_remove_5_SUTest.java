package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class CompactSet_remove_5_SUTest {

    @Test
    public void testRemove() {
        // Create a CompactSet and populate it with a few elements
        CompactSet<String> set = new CompactSet<>();
        assertTrue(set.add("alpha"));
        assertTrue(set.add("beta"));
        assertTrue(set.add("gamma"));
        assertEquals(3, set.size());

        // Remove an existing element
        boolean removedBeta = set.remove("beta");
        assertTrue("remove should return true for an element that exists", removedBeta);
        assertEquals("size should decrease after successful removal", 2, set.size());
        assertFalse("set should no longer contain the removed element", set.contains("beta"));

        // Attempt to remove a non‑existent element
        boolean removedDelta = set.remove("delta");
        assertFalse("remove should return false when the element is not present", removedDelta);
        assertEquals("size should stay the same when removal fails", 2, set.size());

        // Verify that other elements are still present
        assertTrue(set.contains("alpha"));
        assertTrue(set.contains("gamma"));

        // Test removal of a null element (CompactSet permits nulls)
        assertTrue(set.add(null));
        assertEquals(3, set.size());
        boolean removedNull = set.remove(null);
        assertTrue("remove should return true when null is present", removedNull);
        assertEquals("size should decrease after removing null", 2, set.size());
        assertFalse("set should no longer contain null", set.contains(null));
    }
}
