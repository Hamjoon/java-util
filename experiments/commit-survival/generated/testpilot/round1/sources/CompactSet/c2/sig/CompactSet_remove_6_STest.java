package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class CompactSet_remove_6_STest {

    @Test
    public void testRemove() {
        // Create a CompactSet and populate it with a few distinct elements
        CompactSet<String> set = new CompactSet<>();
        assertTrue(set.add("alpha"));
        assertTrue(set.add("beta"));
        assertTrue(set.add("gamma"));
        assertEquals(3, set.size());

        // Removing an element that exists should return true and shrink the set
        boolean removedBeta = set.remove("beta");
        assertTrue("remove should return true for an existing element", removedBeta);
        assertEquals("size should decrease after removal", 2, set.size());
        assertFalse("removed element should no longer be contained", set.contains("beta"));

        // Removing the same element again should return false and leave the set unchanged
        boolean removedBetaAgain = set.remove("beta");
        assertFalse("remove should return false when element is not present", removedBetaAgain);
        assertEquals("size should stay the same after failed removal", 2, set.size());

        // Removing a different existing element
        assertTrue(set.remove("alpha"));
        assertEquals(1, set.size());
        assertFalse(set.contains("alpha"));

        // Removing the last element
        assertTrue(set.remove("gamma"));
        assertEquals(0, set.size());
        assertTrue(set.isEmpty());

        // Removing from an empty set should return false
        assertFalse(set.remove("nonexistent"));

        // Verify that removing null behaves as expected (CompactSet does not allow null keys)
        // The contract of CompactSet is to treat null as a normal object, so we test both cases.
        CompactSet<String> nullSet = new CompactSet<>();
        nullSet.add(null);
        assertEquals(1, nullSet.size());
        assertTrue(nullSet.remove(null));
        assertEquals(0, nullSet.size());
        assertFalse(nullSet.remove(null));
    }
}
