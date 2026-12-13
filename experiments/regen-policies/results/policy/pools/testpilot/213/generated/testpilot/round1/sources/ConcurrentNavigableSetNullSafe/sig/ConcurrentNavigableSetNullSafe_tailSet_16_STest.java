package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.SortedSet;
import java.util.concurrent.ConcurrentSkipListSet;
import java.util.concurrent.ConcurrentNavigableSet;

/**
 * Tests for {@link ConcurrentNavigableSetNullSafe#tailSet(Object)}.
 */
public class ConcurrentNavigableSetNullSafe_tailSet_16_STest {

    @Test
    public void testTailSet() {
        // Prepare a backing concurrent navigable set with known ordering.
        ConcurrentNavigableSet<Integer> backing = new ConcurrentSkipListSet<>();
        backing.add(1);
        backing.add(2);
        backing.add(3);
        backing.add(4);
        backing.add(5);

        // Wrap it with the null‑safe implementation.
        ConcurrentNavigableSetNullSafe<Integer> safeSet = new ConcurrentNavigableSetNullSafe<>(backing);

        // ----- Normal (non‑null) argument -----
        SortedSet<Integer> tail = safeSet.tailSet(3);
        // The tail set should contain 3,4,5
        assertEquals("Tail set should contain three elements", 3, tail.size());
        assertTrue("Tail set should contain 3", tail.contains(3));
        assertTrue("Tail set should contain 4", tail.contains(4));
        assertTrue("Tail set should contain 5", tail.contains(5));

        // Mutating the view should affect the underlying set.
        tail.add(6);
        assertTrue("Underlying set should now contain 6", safeSet.contains(6));
        assertTrue("Tail view should now contain 6", tail.contains(6));

        // ----- Null argument -----
        SortedSet<Integer> nullTail = safeSet.tailSet(null);
        // The null‑safe implementation is expected to return an empty, non‑null set.
        assertNotNull("tailSet(null) must not return null", nullTail);
        assertTrue("tailSet(null) should be empty", nullTail.isEmpty());

        // Ensure that the original set is unchanged by the null call.
        assertEquals("Original set size should remain unchanged", 6, safeSet.size());
    }
}
