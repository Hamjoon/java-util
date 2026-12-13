package com.cedarsoftware.util;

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

        // Wrap it with SealableNavigableSet, specifying the generic type explicitly.
        SealableNavigableSet<Integer> set = new SealableNavigableSet<Integer>(backing);

        // Verify that last() returns the greatest element.
        assertEquals(Integer.valueOf(5), set.last());

        // The SealableNavigableSet may be sealed via its constructor or other API.
        // If a seal operation is available, it can be invoked here; otherwise we simply
        // continue testing read‑only behavior without an explicit seal call.
        // set.seal(); // Uncomment if the implementation provides a seal() method.

        // Verify that last() still works after the (potential) seal.
        assertEquals(Integer.valueOf(5), set.last());

        // Verify that calling last() on an empty SealableNavigableSet throws
        // NoSuchElementException, matching the contract of NavigableSet.last().
        SealableNavigableSet<String> empty = new SealableNavigableSet<String>(new TreeSet<String>());
        try {
            empty.last();
            fail("Expected NoSuchElementException when calling last() on an empty set");
        } catch (NoSuchElementException expected) {
            // Expected exception – test passes.
        }
    }
}
