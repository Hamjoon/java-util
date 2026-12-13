package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.NavigableSet;
import java.util.Iterator;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.concurrent.ConcurrentNavigableMap;

/**
 * Tests for {@link ConcurrentNavigableMapNullSafe#descendingKeySet()}.
 */
public class ConcurrentNavigableMapNullSafe_descendingKeySet_25_SBTest {

    @Test
    public void testDescendingKeySet() {
        // ----- Scenario 1: underlying map is non‑null -----
        ConcurrentNavigableMap<Integer, String> backing = new ConcurrentSkipListMap<>();
        backing.put(1, "a");
        backing.put(2, "b");
        backing.put(3, "c");

        // Explicit generic type arguments are required for the constructor call.
        ConcurrentNavigableMapNullSafe<Integer, String> safe =
                new ConcurrentNavigableMapNullSafe<Integer, String>(backing);
        NavigableSet<Integer> descendingSet = safe.descendingKeySet();

        // The set must reflect the map's keys in descending order.
        assertThat(descendingSet, Matchers.contains(3, 2, 1));

        // Removing a key via the descending set must remove it from the underlying map.
        assertTrue(descendingSet.remove(2));
        assertFalse(backing.containsKey(2));
        assertThat(descendingSet, Matchers.contains(3, 1));

        // The set view is backed by the map and does not support addition.
        try {
            descendingSet.add(4);
            fail("Expected UnsupportedOperationException when adding to a keySet view");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        // ----- Scenario 2: underlying map is null (null‑safe behavior) -----
        ConcurrentNavigableMapNullSafe<Integer, String> safeNull =
                new ConcurrentNavigableMapNullSafe<Integer, String>(null);
        NavigableSet<Integer> nullSet = safeNull.descendingKeySet();

        // The returned set must be non‑null but empty.
        assertNotNull(nullSet);
        assertTrue(nullSet.isEmpty());

        // Operations that would modify the set must be no‑ops or throw the same exception as the non‑null case.
        assertFalse(nullSet.remove(1)); // nothing to remove
        try {
            nullSet.add(5);
            fail("Expected UnsupportedOperationException when adding to a null‑safe keySet view");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        // Iterator should have no elements.
        Iterator<Integer> it = nullSet.iterator();
        assertFalse(it.hasNext());
    }
}
