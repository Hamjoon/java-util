package com.cedarsoftware.util;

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
        // Create a null‑safe wrapper around a real ConcurrentNavigableMap implementation.
        ConcurrentNavigableMapNullSafe<String, Integer> map =
                new ConcurrentNavigableMapNullSafe<>(new ConcurrentSkipListMap<String, Integer>());

        // Populate the map with a few entries.
        map.put("a", 1);
        map.put("c", 3);
        map.put("b", 2);

        // Obtain the navigable key set view.
        NavigableSet<String> keySet = map.navigableKeySet();

        // The view must contain exactly the keys that were put, in natural order.
        assertEquals(3, keySet.size());
        assertThat(keySet, Matchers.contains("a", "b", "c"));

        // Removing a key via the set must remove it from the underlying map.
        assertTrue(keySet.remove("b"));
        assertFalse(map.containsKey("b"));
        assertEquals(2, map.size());

        // The set view is read‑only with respect to addition; it should throw
        // UnsupportedOperationException when add is attempted.
        try {
            keySet.add("d");
            fail("Expected UnsupportedOperationException when adding to the key set view");
        } catch (UnsupportedOperationException expected) {
            // expected behaviour
        }
    }
}
