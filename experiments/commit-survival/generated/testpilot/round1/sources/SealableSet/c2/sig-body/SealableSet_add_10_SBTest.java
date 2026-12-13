package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class SealableSet_add_10_SBTest {

    @Test
    public void testAdd() {
        // Create a fresh SealableSet and verify normal add behavior
        SealableSet<Integer> set = new SealableSet<>();
        assertTrue("First addition of element should return true", set.add(1));
        assertFalse("Adding the same element again should return false", set.add(1));

        // Verify that the set contains exactly one element
        assertEquals("Set should contain exactly one element after duplicate add", 1, set.size());

        // Seal the set and verify that further modifications are prohibited
        set.seal(); // assuming SealableSet provides a seal() method

        try {
            set.add(2);
            fail("Expected IllegalStateException when adding to a sealed set");
        } catch (IllegalStateException expected) {
            // Expected exception – test passes
        }

        // Ensure the set's contents have not changed after the failed add
        assertEquals("Set size should remain unchanged after attempted add to sealed set", 1, set.size());
        assertTrue("Original element should still be present", set.contains(1));
    }
}
