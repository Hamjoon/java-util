package com.cedarsoftware.util;

import org.junit.Test;
import java.util.TreeSet;
import java.lang.reflect.Method;
import static org.junit.Assert.*;

public class SealableNavigableSet_isEmpty_5_STest {

    @Test
    public void testIsEmpty() throws Exception {
        // Create an empty SealableNavigableSet backed by a TreeSet
        SealableNavigableSet<Integer> set = new SealableNavigableSet<Integer>(new TreeSet<Integer>());

        // The set should be empty initially
        assertTrue("Newly created set must be empty", set.isEmpty());

        // Add an element and verify the set is no longer empty
        set.add(42);
        assertFalse("Set should not be empty after adding an element", set.isEmpty());

        // Try to seal the set (if the implementation provides a seal() method)
        // Use reflection so the test compiles even if the method does not exist.
        try {
            Method sealMethod = set.getClass().getMethod("seal");
            sealMethod.invoke(set);
        } catch (NoSuchMethodException ignored) {
            // The implementation does not expose a seal() method; this part of the test is optional.
        }

        // After sealing (or attempting to), the set should still report not empty
        assertFalse("Sealed set should still report not empty after adding an element before sealing",
                set.isEmpty());

        // Clear the set (allowed before sealing) and verify emptiness
        // Re‑create the set to avoid IllegalStateException if clear() is prohibited after sealing.
        set = new SealableNavigableSet<Integer>(new TreeSet<Integer>());
        set.add(1);
        set.clear();
        assertTrue("Set should be empty after clear", set.isEmpty());
    }
}
