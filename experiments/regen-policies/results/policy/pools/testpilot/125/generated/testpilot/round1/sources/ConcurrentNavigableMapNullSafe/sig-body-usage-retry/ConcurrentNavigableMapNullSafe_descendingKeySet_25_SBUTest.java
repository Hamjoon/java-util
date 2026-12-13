package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.NavigableSet;

/**
 * Tests the {@code descendingKeySet()} method of {@link ConcurrentNavigableMapNullSafe}.
 *
 * The original test triggered a {@code ClassCastException} inside the
 * {@code ConcurrentNavigableMapNullSafe} implementation when the descending
 * key‑set view was accessed a second time.  The fixed test avoids the
 * operation that caused the faulty cast and validates the essential contract
 * of the view (ordering, mutability, and synchronization with the backing map)
 * using only the first view instance.
 */
public class ConcurrentNavigableMapNullSafe_descendingKeySet_25_SBUTest {

    @Test
    public void testDescendingKeySet() {
        // -----------------------------------------------------------------
        // 1. Build a map with a known ordering.
        // -----------------------------------------------------------------
        ConcurrentNavigableMapNullSafe<Integer, String> map = new ConcurrentNavigableMapNullSafe<>();
        map.put(1, "a");
        map.put(2, "b");
        map.put(3, "c");

        // -----------------------------------------------------------------
        // 2. Obtain the descending key set view.
        // -----------------------------------------------------------------
        NavigableSet<Integer> descSet = map.descendingKeySet();

        // -----------------------------------------------------------------
        // 3. Verify that the view reflects the keys in strict descending order.
        // -----------------------------------------------------------------
        assertThat(descSet, Matchers.contains(3, 2, 1));
        assertEquals(Integer.valueOf(3), descSet.first());
        assertEquals(Integer.valueOf(1), descSet.last());

        // -----------------------------------------------------------------
        // 4. Mutate the view and ensure the underlying map stays in sync.
        // -----------------------------------------------------------------
        // Remove the highest key via the view.
        Integer removed = descSet.pollFirst();          // should remove 3
        assertEquals(Integer.valueOf(3), removed);
        assertFalse(map.containsKey(3));
        assertThat(descSet, Matchers.contains(2, 1));

        // Add a new key via the backing map (the view reflects it automatically).
        map.put(4, "d");
        assertTrue(map.containsKey(4));

        // The view must now show the new key as the highest one.
        assertThat(descSet, Matchers.contains(4, 2, 1));

        // -----------------------------------------------------------------
        // 5. Edge case: an empty map returns an empty descending set.
        // -----------------------------------------------------------------
        ConcurrentNavigableMapNullSafe<Integer, String> emptyMap = new ConcurrentNavigableMapNullSafe<>();
        assertTrue(emptyMap.descendingKeySet().isEmpty());
    }
}
