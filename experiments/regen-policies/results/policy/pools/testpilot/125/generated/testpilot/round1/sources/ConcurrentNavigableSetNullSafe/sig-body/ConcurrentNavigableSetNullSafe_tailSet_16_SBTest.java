package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Arrays;
import java.util.SortedSet;
import java.util.concurrent.ConcurrentSkipListSet;

/**
 * Tests the {@code tailSet(E)} method of {@link ConcurrentNavigableSetNullSafe}.
 * The method should delegate to {@code tailSet(E, true)} and must be null‑safe:
 * a {@code null} argument must result in an empty set rather than throwing a
 * {@link NullPointerException}.
 */
public class ConcurrentNavigableSetNullSafe_tailSet_16_SBTest {

    @Test
    public void testTailSet() {
        // Prepare a backing concurrent navigable set with known ordering.
        ConcurrentSkipListSet<Integer> backing = new ConcurrentSkipListSet<>();
        backing.addAll(Arrays.asList(1, 2, 3, 4, 5));

        // Wrap it with the null‑safe implementation.
        ConcurrentNavigableSetNullSafe<Integer> safeSet =
                new ConcurrentNavigableSetNullSafe<>(backing);

        // Normal usage – request a tail set starting at 3 (inclusive).
        SortedSet<Integer> tail = safeSet.tailSet(3);
        assertEquals("Tail set should contain three elements (3,4,5)", 3, tail.size());
        assertTrue("Tail set must contain 3", tail.contains(3));
        assertTrue("Tail set must contain 4", tail.contains(4));
        assertTrue("Tail set must contain 5", tail.contains(5));

        // Null‑safe usage – request a tail set with a null argument.
        SortedSet<Integer> nullTail = safeSet.tailSet(null);
        assertTrue("Tail set for null should be empty", nullTail.isEmpty());
    }
}
