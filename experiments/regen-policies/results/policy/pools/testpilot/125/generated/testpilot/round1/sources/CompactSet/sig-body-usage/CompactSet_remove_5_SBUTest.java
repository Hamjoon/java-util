package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class CompactSet_remove_5_SBUTest {

    @Test
    public void testRemove() {
        // Create a CompactSet and populate it
        CompactSet<String> set = new CompactSet<>();
        assertTrue("Set should be empty initially", set.isEmpty());

        // Add elements
        assertTrue(set.add("alpha"));
        assertTrue(set.add("beta"));
        assertTrue(set.add("gamma"));
        assertEquals("Set size should be 3 after adds", 3, set.size());

        // Remove an existing element
        boolean removedAlpha = set.remove("alpha");
        assertTrue("remove(\"alpha\") should return true for existing element", removedAlpha);
        assertFalse("Set should no longer contain \"alpha\" after removal", set.contains("alpha"));
        assertEquals("Set size should be 2 after removing one element", 2, set.size());

        // Attempt to remove a non‑existing element
        boolean removedDelta = set.remove("delta");
        assertFalse("remove(\"delta\") should return false when element is absent", removedDelta);
        assertEquals("Set size should remain unchanged after failed removal", 2, set.size());

        // Remove another existing element
        boolean removedBeta = set.remove("beta");
        assertTrue("remove(\"beta\") should return true for existing element", removedBeta);
        assertFalse("Set should no longer contain \"beta\" after removal", set.contains("beta"));
        assertEquals("Set size should be 1 after second successful removal", 1, set.size());

        // Remove the last element
        boolean removedGamma = set.remove("gamma");
        assertTrue("remove(\"gamma\") should return true for the last element", removedGamma);
        assertTrue("Set should be empty after removing all elements", set.isEmpty());

        // Removing from an empty set should return false
        assertFalse("remove on empty set should return false", set.remove("any"));
    }
}
