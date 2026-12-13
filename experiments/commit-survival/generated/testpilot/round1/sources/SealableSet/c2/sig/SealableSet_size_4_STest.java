package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableSet;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link SealableSet#size()}.
 */
public class SealableSet_size_4_STest {

    @Test
    public void testSize() {
        // Create an empty SealableSet
        SealableSet<String> set = new SealableSet<>();

        // Initially the size should be zero
        assertEquals("Empty set should have size 0", 0, set.size());

        // Add a couple of distinct elements
        assertTrue("First add should succeed", set.add("alpha"));
        assertTrue("Second add should succeed", set.add("beta"));
        assertEquals("Set should contain two distinct elements", 2, set.size());

        // Adding a duplicate element must not change the size
        assertFalse("Adding duplicate should return false", set.add("alpha"));
        assertEquals("Size should remain unchanged after duplicate add", 2, set.size());

        // Seal the set – size must stay the same after sealing
        set.seal();
        assertEquals("Size after sealing should stay the same", 2, set.size());

        // Verify that size is still correct after attempting a prohibited modification
        try {
            set.add("gamma");
            fail("Adding to a sealed set should throw IllegalStateException");
        } catch (IllegalStateException expected) {
            // expected exception
        }
        assertEquals("Size must remain unchanged after failed add", 2, set.size());

        // For completeness, ensure that size reflects removal when the set is not sealed
        // (Create a fresh, mutable set for this part)
        SealableSet<String> mutableSet = new SealableSet<>();
        mutableSet.add("one");
        mutableSet.add("two");
        mutableSet.add("three");
        assertEquals("Mutable set should have size 3", 3, mutableSet.size());
        assertTrue("Removal should succeed", mutableSet.remove("two"));
        assertEquals("Size after removal should be 2", 2, mutableSet.size());
    }
}
