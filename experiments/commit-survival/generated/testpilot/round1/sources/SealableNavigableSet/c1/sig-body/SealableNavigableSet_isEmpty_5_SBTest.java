package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableNavigableSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.TreeSet;

/**
 * Tests for {@link SealableNavigableSet#isEmpty()}.
 */
public class SealableNavigableSet_isEmpty_5_SBTest {

    @Test
    public void testIsEmpty() {
        // Create an empty underlying NavigableSet and wrap it.
        SealableNavigableSet<Integer> sealableSet = new SealableNavigableSet<>(new TreeSet<>());

        // The wrapper should report empty when the underlying set is empty.
        assertTrue("SealableNavigableSet should be empty initially", sealableSet.isEmpty());

        // Add an element through the wrapper – it delegates to the underlying set.
        sealableSet.add(42);

        // After adding an element, isEmpty() must return false.
        assertFalse("SealableNavigableSet should not be empty after adding an element", sealableSet.isEmpty());

        // Seal the set (makes it read‑only) and verify that isEmpty() still reflects the current state.
        sealableSet.seal();
        assertFalse("SealableNavigableSet should still report not empty after sealing", sealableSet.isEmpty());

        // Remove the element and confirm that isEmpty() returns true again.
        sealableSet.remove(42);
        assertTrue("SealableNavigableSet should be empty after removing the element", sealableSet.isEmpty());
    }
}
