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
        // ----- non‑null underlying map -------------------------------------------------
        ConcurrentSkipListMap<String, Integer> base = new ConcurrentSkipListMap<>();
        base.put("a", 1);
        base.put("c", 3);
        base.put("b", 2); // insertion order does not matter; map is sorted

        // wrap the map with the null‑safe implementation
        ConcurrentNavigableMapNullSafe<String, Integer> wrapper =
                new ConcurrentNavigableMapNullSafe<String, Integer>(base);

        // obtain the live key set view
        NavigableSet<String> keySet = wrapper.keySet();

        // the set must reflect the underlying map's keys, be sorted and have the correct size
        assertEquals("Key set size should match map size", 3, keySet.size());
        assertThat("Key set should be sorted", keySet, Matchers.contains("a", "b", "c"));

        // modifications through the key set must affect the underlying map
        assertTrue("Removing an existing key via keySet should succeed", keySet.remove("b"));
        assertFalse("Underlying map should no longer contain the removed key", base.containsKey("b"));
        assertEquals("Key set size should shrink after removal", 2, keySet.size());

        // ----- null underlying map ----------------------------------------------------
        // construct a wrapper that holds a null map (the class is designed to be null‑safe)
        ConcurrentNavigableMapNullSafe<String, Integer> nullWrapper =
                new ConcurrentNavigableMapNullSafe<String, Integer>(null);

        // keySet on a null‑backed map must be a non‑null, empty NavigableSet
        NavigableSet<String> nullKeySet = nullWrapper.keySet();
        assertNotNull("keySet() must never return null, even when the backing map is null", nullKeySet);
        assertTrue("keySet() on a null‑backed map should be empty", nullKeySet.isEmpty());

        // operations on the empty set must be safe and have no effect
        assertFalse("Removing a non‑existent key from an empty keySet should return false", nullKeySet.remove("any"));
        assertEquals("Empty keySet should remain empty after a failed removal", 0, nullKeySet.size());
    }
}
