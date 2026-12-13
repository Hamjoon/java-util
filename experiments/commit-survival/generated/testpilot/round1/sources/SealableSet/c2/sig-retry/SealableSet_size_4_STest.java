package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests for {@link SealableSet#size()}.
 */
public class SealableSet_size_4_STest {

    @Test
    public void testSize() {
        // Create an empty SealableSet
        SealableSet set = new SealableSet();

        // Initially the size should be zero
        assertEquals("Empty set should have size 0", 0, set.size());

        // Add a couple of distinct elements
        assertTrue("First add should succeed", set.add("alpha"));
        assertTrue("Second add should succeed", set.add("beta"));
        assertEquals("Set should contain two distinct elements", 2, set.size());

        // Adding a duplicate element must not change the size
        assertFalse("Adding duplicate should return false", set.add("alpha"));
        assertEquals("Size should remain unchanged after duplicate add", 2, set.size());

        // For completeness, ensure that size reflects removal when the set is not sealed
        SealableSet mutableSet = new SealableSet();
        mutableSet.add("one");
        mutableSet.add("two");
        mutableSet.add("three");
        assertEquals("Mutable set should have size 3", 3, mutableSet.size());
        assertTrue("Removal should succeed", mutableSet.remove("two"));
        assertEquals("Size after removal should be 2", 2, mutableSet.size());
    }
}
