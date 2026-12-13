package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableNavigableSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.TreeSet;

/**
 * Tests for {@link SealableNavigableSet#ceiling(Object)}.
 */
public class SealableNavigableSet_ceiling_15_SBTest {

    @Test
    public void testCeiling() {
        // Arrange: create a SealableNavigableSet backed by a TreeSet and populate it.
        SealableNavigableSet<Integer> set = new SealableNavigableSet<>(new TreeSet<>());
        set.add(1);
        set.add(3);
        set.add(5);

        // Act & Assert: normal (non‑sealed) behavior.
        assertEquals(Integer.valueOf(1), set.ceiling(0));   // smallest element >= 0
        assertEquals(Integer.valueOf(3), set.ceiling(2));   // next element after 2
        assertEquals(Integer.valueOf(3), set.ceiling(3));   // exact match
        assertEquals(Integer.valueOf(5), set.ceiling(4));   // next element after 4
        assertNull(set.ceiling(6));                         // no element >= 6

        // Seal the set – this should not affect read‑only operations like ceiling().
        set.seal();

        // Act & Assert: behavior after sealing remains identical.
        assertEquals(Integer.valueOf(1), set.ceiling(0));
        assertEquals(Integer.valueOf(3), set.ceiling(2));
        assertEquals(Integer.valueOf(3), set.ceiling(3));
        assertEquals(Integer.valueOf(5), set.ceiling(4));
        assertNull(set.ceiling(6));
    }
}
