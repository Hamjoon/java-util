package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class SealableSet_clear_15_STest {

    @Test
    public void testClear() {
        // Create a SealableSet and populate it
        SealableSet<String> set = new SealableSet<>();
        set.add("alpha");
        set.add("beta");
        set.add("gamma");

        // Verify the set contains the expected elements
        assertEquals(3, set.size());
        assertTrue(set.contains("alpha"));
        assertTrue(set.contains("beta"));
        assertTrue(set.contains("gamma"));

        // Clear the set and verify it is empty
        set.clear();
        assertEquals(0, set.size());
        assertTrue(set.isEmpty());

        // Re‑populate, seal the set and verify clear() throws IllegalStateException
        set.add("delta");
        set.add("epsilon");
        set.seal(); // make the set immutable

        try {
            set.clear();
            fail("Expected IllegalStateException when clearing a sealed SealableSet");
        } catch (IllegalStateException expected) {
            // expected exception – test passes
        }

        // Ensure the elements are still present after the failed clear attempt
        assertEquals(2, set.size());
        assertTrue(set.contains("delta"));
        assertTrue(set.contains("epsilon"));
    }
}
