package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableNavigableSet;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.NoSuchElementException;
import java.util.TreeSet;

/**
 * Tests for {@link SealableNavigableSet#last()}.
 */
public class SealableNavigableSet_last_10_STest {

    @Test
    public void testLast() {
        // Create a backing TreeSet with a few elements.
        TreeSet<Integer> backing = new TreeSet<>();
        backing.add(10);
        backing.add(5);
        backing.add(20);

        // Wrap it with SealableNavigableSet.
        SealableNavigableSet<Integer> set = new SealableNavigableSet<>(backing);

        // The greatest element should be 20.
        assertEquals(Integer.valueOf(20), set.last());

        // Add a larger element and verify that last() reflects the change.
        set.add(30);
        assertEquals(Integer.valueOf(30), set.last());

        // Seal the set – after sealing the collection should be immutable,
        // but read‑only operations like last() must still work.
        set.seal();
        assertEquals(Integer.valueOf(30), set.last());

        // Verify that calling last() on an empty SealableNavigableSet throws
        // NoSuchElementException, as required by the NavigableSet contract.
        SealableNavigableSet<Integer> empty = new SealableNavigableSet<>(new TreeSet<Integer>());
        try {
            empty.last();
            fail("Expected NoSuchElementException when calling last() on an empty set");
        } catch (NoSuchElementException expected) {
            // Expected exception – test passes.
        }
    }
}
