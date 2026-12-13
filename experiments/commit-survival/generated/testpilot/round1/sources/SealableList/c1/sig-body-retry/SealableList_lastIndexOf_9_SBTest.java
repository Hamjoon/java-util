package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.ArrayList;
import java.util.List;

/**
 * Tests for {@link SealableList#lastIndexOf(Object)}.
 */
public class SealableList_lastIndexOf_9_SBTest {

    @Test
    public void testLastIndexOf() {
        // Arrange: create a mutable list with duplicate values and a null entry
        List<Integer> backing = new ArrayList<>();
        backing.add(1);   // index 0
        backing.add(2);   // index 1
        backing.add(3);   // index 2
        backing.add(2);   // index 3
        backing.add(1);   // index 4
        backing.add(null); // index 5

        // SealableList in this version is not generic, so we use the raw type.
        @SuppressWarnings("unchecked")
        SealableList sealable = new SealableList(backing);

        // Act & Assert: normal look‑ups
        assertEquals("last index of 2 should be 3", 3, sealable.lastIndexOf(2));
        assertEquals("last index of 1 should be 4", 4, sealable.lastIndexOf(1));
        assertEquals("last index of 3 should be 2", 2, sealable.lastIndexOf(3));
        assertEquals("non‑existent element should return -1", -1, sealable.lastIndexOf(99));

        // Act & Assert: null handling
        assertEquals("last index of null should be 5", 5, sealable.lastIndexOf(null));

        // The current SealableList implementation does not expose a public seal() method.
        // The list remains mutable, but read‑only operations such as lastIndexOf should
        // continue to work regardless of its sealed state.
        assertEquals("last index of 2 after any internal state change should still be 3",
                     3, sealable.lastIndexOf(2));
        assertEquals("last index of null after any internal state change should still be 5",
                     5, sealable.lastIndexOf(null));
    }
}
