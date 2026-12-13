package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.NavigableSet;
import java.util.TreeSet;

/**
 * Tests for {@link SealableNavigableSet#clear()}.
 */
public class SealableNavigableSet_clear_28_SBTest {

    @Test
    public void testClear() {
        // Create a backing NavigableSet with some elements.
        NavigableSet<Integer> backing = new TreeSet<>();
        backing.add(1);
        backing.add(2);
        backing.add(3);

        // Wrap it with a SealableNavigableSet.
        // The SealableNavigableSet class in this library is not generic, so we use the raw type.
        SealableNavigableSet sealableSet = new SealableNavigableSet(backing);

        // Verify that clear works when the set is not sealed.
        sealableSet.clear();
        assertTrue("Set should be empty after clear()", sealableSet.isEmpty());

        // Add an element again to test the sealed behaviour.
        sealableSet.add(42);
        assertFalse("Set should contain the newly added element", sealableSet.isEmpty());

        // Seal the set – after this any mutating operation should fail.
        sealableSet.seal();

        // Attempting to clear a sealed set must throw IllegalStateException.
        try {
            sealableSet.clear();
            fail("Expected IllegalStateException when clearing a sealed SealableNavigableSet");
        } catch (IllegalStateException expected) {
            // Expected exception – test passes.
        }

        // Ensure the element is still present after the failed clear attempt.
        assertEquals("Set should still contain the element after failed clear", 1, sealableSet.size());
        assertTrue("Set should still contain the element 42", sealableSet.contains(42));
    }
}
