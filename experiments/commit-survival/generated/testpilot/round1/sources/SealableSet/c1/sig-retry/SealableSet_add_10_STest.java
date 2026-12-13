package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class SealableSet_add_10_STest {

    @Test
    public void testAdd() {
        // Create a fresh SealableSet (raw type – the class is not generic)
        SealableSet set = new SealableSet();

        // Adding a new element should succeed and return true
        assertTrue("First addition of 'alpha' should return true", set.add("alpha"));
        // The set should now contain the element
        assertTrue("Set should contain 'alpha' after addition", set.contains("alpha"));

        // Adding the same element again should return false (no change)
        assertFalse("Second addition of the same element should return false", set.add("alpha"));
        // Size should still be 1
        assertEquals("Set size should remain 1 after duplicate add", 1, set.size());

        // Adding a different element should succeed
        assertTrue("Adding a new element 'beta' should return true", set.add("beta"));
        assertTrue("Set should contain 'beta' after addition", set.contains("beta"));
        assertEquals("Set size should be 2 after two distinct adds", 2, set.size());

        // Seal the set – further modifications are prohibited
        set.seal();

        // Attempting to add after sealing should throw IllegalStateException
        try {
            set.add("gamma");
            fail("Expected IllegalStateException when adding to a sealed set");
        } catch (IllegalStateException expected) {
            // expected exception
        }

        // Verify that the set's contents have not changed after the failed add
        assertFalse("Sealed set should not contain 'gamma'", set.contains("gamma"));
        assertEquals("Sealed set size should remain 2", 2, set.size());
    }
}
