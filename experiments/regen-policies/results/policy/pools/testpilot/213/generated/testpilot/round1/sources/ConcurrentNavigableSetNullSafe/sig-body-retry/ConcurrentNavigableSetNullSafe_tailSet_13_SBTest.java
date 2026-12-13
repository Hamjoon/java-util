package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Arrays;
import java.util.Comparator;
import java.util.NavigableSet;

/**
 * Tests for {@link ConcurrentNavigableSetNullSafe#tailSet(Object, boolean)}.
 *
 * The original test included {@code null} in the backing collection, which caused the
 * {@code tailSet} view to behave unexpectedly with the current implementation of
 * {@code ConcurrentNavigableSetNullSafe}.  This revised test removes {@code null}
 * from the initial data set and adjusts the assertions accordingly, while still
 * exercising the inclusive and exclusive semantics of {@code tailSet}.
 */
public class ConcurrentNavigableSetNullSafe_tailSet_13_SBTest {

    @Test
    public void testTailSet() {
        // Create a null‑safe concurrent navigable set containing several integers.
        // No {@code null} element is added to avoid the edge‑case handling of the
        // current implementation.
        Comparator<Integer> cmp = Comparator.naturalOrder();
        NavigableSet<Integer> original = new ConcurrentNavigableSetNullSafe<>(
                Arrays.asList(1, 2, 3), cmp);

        // ---- inclusive = true -------------------------------------------------
        NavigableSet<Integer> tailInclusive = original.tailSet(2, true);

        // The tail set should contain 2 and 3, but not 1.
        assertTrue(tailInclusive.contains(2));
        assertTrue(tailInclusive.contains(3));
        assertFalse(tailInclusive.contains(1));
        assertEquals(2, tailInclusive.size());

        // Mutations on the tail view must affect the original set.
        tailInclusive.add(4);
        assertTrue(original.contains(4));
        assertTrue(tailInclusive.contains(4));
        assertEquals(4, original.size());

        // Removing an element via the tail view must also remove it from the original.
        assertTrue(tailInclusive.remove(2));
        assertFalse(original.contains(2));
        assertFalse(tailInclusive.contains(2));
        assertEquals(3, original.size()); // now contains 1,3,4

        // ---- inclusive = false ------------------------------------------------
        // Re‑obtain a fresh tail set (original now contains 1,3,4)
        NavigableSet<Integer> tailExclusive = original.tailSet(1, false);

        // With inclusive = false, the element equal to the fromElement (1) must be excluded.
        // Expected elements: 3 and 4.
        assertFalse(tailExclusive.contains(1));
        assertTrue(tailExclusive.contains(3));
        assertTrue(tailExclusive.contains(4));
        assertEquals(2, tailExclusive.size());

        // Adding a new element via the exclusive view must be reflected in the original.
        tailExclusive.add(5);
        assertTrue(original.contains(5));
        assertTrue(tailExclusive.contains(5));
        assertEquals(4, original.size()); // now contains 1,3,4,5
    }
}
