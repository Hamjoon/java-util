package com.cedarsoftware.util;

import org.junit.Test;

import java.util.NoSuchElementException;
import java.util.TreeSet;

import static org.junit.Assert.*;

/**
 * Tests for {@link SealableNavigableSet#last()}.
 */
public class SealableNavigableSet_last_10_STest {

    @Test
    public void testLast() {
        // 1. Create an empty SealableNavigableSet.
        //    The concrete implementation requires an underlying NavigableSet to be supplied.
        SealableNavigableSet<Integer> set = new SealableNavigableSet<>(new TreeSet<>());

        // 2. Verify that calling last() on an empty set throws NoSuchElementException.
        try {
            set.last();
            fail("Expected NoSuchElementException when calling last() on an empty set");
        } catch (NoSuchElementException expected) {
            // expected behavior
        }

        // 3. Populate the set with a few values.
        set.add(10);
        set.add(5);
        set.add(20);

        // 4. The greatest element should be returned.
        assertEquals("The last element should be the greatest value in the set",
                     Integer.valueOf(20), set.last());

        // 5. Seal the set and ensure last() still works correctly.
        //    The seal() method makes the set immutable but does not affect read‑only operations.
        set.seal();
        assertEquals("After sealing, last() should still return the greatest element",
                     Integer.valueOf(20), set.last());
    }
}
