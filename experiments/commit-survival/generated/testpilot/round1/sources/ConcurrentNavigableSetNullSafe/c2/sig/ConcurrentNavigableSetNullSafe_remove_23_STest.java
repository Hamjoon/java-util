package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.ConcurrentSkipListSet;

/**
 * Tests for {@link ConcurrentNavigableSetNullSafe#remove(Object)}.
 */
public class ConcurrentNavigableSetNullSafe_remove_23_STest {

    @Test
    public void testRemove() {
        // Create a ConcurrentNavigableSetNullSafe that wraps a real concurrent set.
        ConcurrentNavigableSetNullSafe<Integer> set =
                new ConcurrentNavigableSetNullSafe<>(new ConcurrentSkipListSet<>());

        // The set is initially empty – removing anything should return false.
        assertFalse("Removing from an empty set should return false", set.remove(42));
        assertFalse("Removing null from an empty set should return false", set.remove(null));

        // Add a non‑null element and verify removal semantics.
        assertTrue("Adding element should succeed", set.add(1));
        assertTrue("Removing an existing element should return true", set.remove(1));
        assertFalse("Removing the same element again should return false", set.remove(1));

        // Adding another element to ensure the set still works after a removal.
        assertTrue("Adding another element should succeed", set.add(2));
        assertFalse("Removing a non‑present element should return false", set.remove(3));

        // Null handling – the implementation is expected to be null‑safe and simply return false.
        assertFalse("Removing null should return false and not throw", set.remove(null));
    }
}
