package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.NavigableSet;
import java.util.concurrent.ConcurrentSkipListMap;

/**
 * Tests for {@link ConcurrentNavigableMapNullSafe#keySet()}.
 */
public class ConcurrentNavigableMapNullSafe_keySet_27_STest {

    @Test
    public void testKeySet() {
        // ----- normal (non‑null) underlying map -----
        ConcurrentSkipListMap<String, Integer> underlying = new ConcurrentSkipListMap<>();
        underlying.put("a", 1);
        underlying.put("c", 3);
        underlying.put("b", 2); // insertion order does not matter – map is sorted

        // wrap the map with the null‑safe implementation
        // Explicit type arguments are required for the constructor call
        ConcurrentNavigableMapNullSafe<String, Integer> safe =
                new ConcurrentNavigableMapNullSafe<String, Integer>(underlying);

        // obtain the key set
        NavigableSet<String> keys = safe.keySet();

        // basic non‑null expectations
        assertNotNull("keySet() must never return null", keys);
        assertEquals("Unexpected number of keys", 3, keys.size());
        // the set must be sorted according to the natural ordering of the keys
        assertThat("Keys are not in the expected order", keys, Matchers.contains("a", "b", "c"));
        assertEquals("First key is incorrect", "a", keys.first());
        assertEquals("Last key is incorrect", "c", keys.last());

        // modifications through the returned set must affect the underlying map
        assertTrue("Removal of an existing key should succeed", keys.remove("b"));
        assertFalse("Underlying map should no longer contain the removed key", underlying.containsKey("b"));
        assertEquals("Size after removal is incorrect", 2, keys.size());

        // ----- null underlying map (null‑safe behaviour) -----
        // Explicit type arguments are also required here
        ConcurrentNavigableMapNullSafe<String, Integer> safeWithNull =
                new ConcurrentNavigableMapNullSafe<String, Integer>(null);
        NavigableSet<String> emptyKeys = safeWithNull.keySet();

        assertNotNull("keySet() must return a non‑null empty set when the delegate map is null", emptyKeys);
        assertTrue("keySet() should be empty when the delegate map is null", emptyKeys.isEmpty());
    }
}
