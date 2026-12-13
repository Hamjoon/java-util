package com.cedarsoftware.util;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.NavigableSet;
import java.util.concurrent.ConcurrentSkipListMap;

/**
 * Tests for {@link ConcurrentNavigableMapNullSafe#navigableKeySet()}.
 */
public class ConcurrentNavigableMapNullSafe_navigableKeySet_24_STest {

    @Test
    public void testNavigableKeySet() {
        // ----- 1. Normal map with entries -------------------------------------------------
        ConcurrentSkipListMap<Integer, String> backingMap = new ConcurrentSkipListMap<>();
        backingMap.put(1, "one");
        backingMap.put(2, "two");
        backingMap.put(5, "five");

        // Explicit generic arguments are required for the constructor call.
        ConcurrentNavigableMapNullSafe<Integer, String> safeMap =
                new ConcurrentNavigableMapNullSafe<Integer, String>(backingMap);

        // The navigableKeySet should reflect the keys present in the backing map.
        NavigableSet<Integer> keySet = safeMap.navigableKeySet();
        assertThat(keySet, Matchers.contains(1, 2, 5));

        // Removing a key via the view must remove it from the backing map as well.
        assertTrue(keySet.remove(2));
        assertFalse(backingMap.containsKey(2));
        assertThat(keySet, Matchers.contains(1, 5));

        // The view is read‑only with respect to additions – it should throw
        // UnsupportedOperationException when add is attempted.
        try {
            keySet.add(3);
            fail("Expected UnsupportedOperationException when adding to navigableKeySet view");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        // ----- 2. Null backing map --------------------------------------------------------
        // The wrapper should be null‑safe: a null backing map yields an empty, immutable set.
        ConcurrentNavigableMapNullSafe<Integer, String> nullSafeMap =
                new ConcurrentNavigableMapNullSafe<Integer, String>(null);
        NavigableSet<Integer> nullKeySet = nullSafeMap.navigableKeySet();

        // The set must be empty.
        assertTrue(nullKeySet.isEmpty());

        // Any mutating operation must be a no‑op or throw UnsupportedOperationException.
        try {
            nullKeySet.remove(1);
            // removal on an empty set is allowed and simply returns false.
        } catch (Exception e) {
            fail("Removal on empty null‑safe key set should not throw, but got: " + e);
        }

        try {
            nullKeySet.add(1);
            fail("Expected UnsupportedOperationException when adding to null‑safe key set");
        } catch (UnsupportedOperationException expected) {
            // expected
        }
    }
}
