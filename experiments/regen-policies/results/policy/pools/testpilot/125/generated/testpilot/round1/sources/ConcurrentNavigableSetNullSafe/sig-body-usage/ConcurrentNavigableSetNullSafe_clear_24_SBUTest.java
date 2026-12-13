package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.TreeSet;

/**
 * Tests for {@link ConcurrentNavigableSetNullSafe#clear()}.
 */
public class ConcurrentNavigableSetNullSafe_clear_24_SBUTest {

    @Test
    public void testClear() {
        // Create a backing NavigableSet (TreeSet) and wrap it with the null‑safe concurrent version.
        ConcurrentNavigableSetNullSafe<Integer> set = new ConcurrentNavigableSetNullSafe<>(new TreeSet<>());

        // Populate the set with a few elements.
        assertTrue(set.add(1));
        assertTrue(set.add(2));
        assertTrue(set.add(3));

        // Verify the set contains the expected elements.
        assertEquals(3, set.size());
        assertTrue(set.contains(1));
        assertTrue(set.contains(2));
        assertTrue(set.contains(3));
        assertFalse(set.isEmpty());

        // Clear the set and verify it is empty.
        set.clear();
        assertEquals(0, set.size());
        assertTrue(set.isEmpty());

        // Re‑clear an already empty set – should be a no‑op and not throw.
        set.clear();
        assertEquals(0, set.size());
        assertTrue(set.isEmpty());

        // After clearing, the set should still be functional.
        assertTrue(set.add(42));
        assertEquals(1, set.size());
        assertTrue(set.contains(42));
    }
}
