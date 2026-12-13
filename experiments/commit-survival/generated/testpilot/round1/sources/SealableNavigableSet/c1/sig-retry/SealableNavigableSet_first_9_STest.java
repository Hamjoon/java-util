package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.NoSuchElementException;
import java.util.TreeSet;

/**
 * Tests for {@link SealableNavigableSet#first()}.
 */
public class SealableNavigableSet_first_9_STest {

    @Test
    public void testFirst() {
        // Create a mutable SealableNavigableSet backed by a TreeSet and populate it with unordered integers.
        SealableNavigableSet<Integer> set = new SealableNavigableSet<>(new TreeSet<>());
        set.add(5);
        set.add(2);
        set.add(9);
        set.add(7);

        // The natural ordering of Integer should make 2 the first (lowest) element.
        assertEquals("The first element should be the smallest value (2).",
                     Integer.valueOf(2), set.first());

        // Seal the set – it becomes immutable, but first() must still return the same element.
        set.seal();
        assertEquals("After sealing, first() should still return the smallest value (2).",
                     Integer.valueOf(2), set.first());

        // Verify that calling first() on an empty SealableNavigableSet throws NoSuchElementException.
        SealableNavigableSet<String> emptySet = new SealableNavigableSet<>(new TreeSet<>());
        try {
            emptySet.first();
            fail("Calling first() on an empty set should throw NoSuchElementException.");
        } catch (NoSuchElementException expected) {
            // Expected exception – test passes.
        }
    }
}
