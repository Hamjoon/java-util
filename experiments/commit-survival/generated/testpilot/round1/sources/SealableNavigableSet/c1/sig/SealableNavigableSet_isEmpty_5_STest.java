package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableNavigableSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class SealableNavigableSet_isEmpty_5_STest {

    @Test
    public void testIsEmpty() {
        // Create an empty SealableNavigableSet
        SealableNavigableSet<Integer> set = new SealableNavigableSet<>();

        // The set should be empty initially
        assertTrue("Newly created set must be empty", set.isEmpty());

        // Add an element and verify the set is no longer empty
        set.add(42);
        assertFalse("Set should not be empty after adding an element", set.isEmpty());

        // Seal the set and verify that isEmpty still reports correctly
        set.seal();
        assertFalse("Sealed set should still report not empty after adding an element before sealing", set.isEmpty());

        // Clear the set (allowed before sealing) and verify emptiness
        // Note: clear is allowed before sealing; after sealing it would throw, but we test before sealing only.
        set = new SealableNavigableSet<>(); // recreate to avoid IllegalStateException on clear after seal
        set.add(1);
        set.clear();
        assertTrue("Set should be empty after clear", set.isEmpty());
    }
}
