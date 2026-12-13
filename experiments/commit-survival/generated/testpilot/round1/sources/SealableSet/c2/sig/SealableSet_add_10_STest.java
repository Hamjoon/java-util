package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class SealableSet_add_10_STest {

    @Test
    public void testAdd() {
        // Create a new SealableSet and verify normal add behavior
        SealableSet<String> set = new SealableSet<>();

        // Adding a new element should return true and the element should be present
        assertTrue("First add of 'alpha' should return true", set.add("alpha"));
        assertTrue("Set should contain 'alpha' after add", set.contains("alpha"));

        // Adding the same element again should return false and not change the set size
        int sizeAfterFirstAdd = set.size();
        assertFalse("Second add of duplicate 'alpha' should return false", set.add("alpha"));
        assertEquals("Set size should remain unchanged after duplicate add", sizeAfterFirstAdd, set.size());

        // Seal the set and verify that further modifications are prohibited
        set.seal();

        try {
            set.add("beta");
            fail("Adding an element to a sealed set should throw IllegalStateException");
        } catch (IllegalStateException expected) {
            // Expected exception – test passes
        }

        // Ensure the sealed set still contains the original element and no new elements were added
        assertTrue("Sealed set should still contain the original element 'alpha'", set.contains("alpha"));
        assertFalse("Sealed set should not contain the element 'beta' that was not added", set.contains("beta"));
    }
}
