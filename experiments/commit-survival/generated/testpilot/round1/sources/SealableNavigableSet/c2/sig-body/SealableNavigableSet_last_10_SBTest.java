package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableNavigableSet;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.NoSuchElementException;
import java.util.TreeSet;

/**
 * Tests the {@code last()} method of {@link SealableNavigableSet}.
 */
public class SealableNavigableSet_last_10_SBTest {

    @Test
    public void testLast() {
        // Create a backing TreeSet with a known ordering.
        TreeSet<Integer> backing = new TreeSet<>();
        backing.add(5);
        backing.add(1);
        backing.add(3);

        // Wrap it with SealableNavigableSet.
        SealableNavigableSet<Integer> set = new SealableNavigableSet<>(backing);

        // Verify that last() returns the greatest element.
        assertEquals(Integer.valueOf(5), set.last());

        // Seal the set and verify that read‑only operations still work.
        set.seal();
        assertEquals(Integer.valueOf(5), set.last());

        // Verify that calling last() on an empty SealableNavigableSet throws
        // NoSuchElementException, matching the contract of NavigableSet.last().
        SealableNavigableSet<String> empty = new SealableNavigableSet<>(new TreeSet<>());
        try {
            empty.last();
            fail("Expected NoSuchElementException when calling last() on an empty set");
        } catch (NoSuchElementException expected) {
            // Expected exception – test passes.
        }
    }
}
