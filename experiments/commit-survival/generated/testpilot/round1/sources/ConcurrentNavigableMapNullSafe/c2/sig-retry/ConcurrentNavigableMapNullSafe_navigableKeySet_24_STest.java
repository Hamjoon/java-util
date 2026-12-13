package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.NavigableSet;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.concurrent.ConcurrentNavigableMap;

/**
 * Tests for {@link ConcurrentNavigableMapNullSafe#navigableKeySet()}.
 */
public class ConcurrentNavigableMapNullSafe_navigableKeySet_24_STest {

    @Test
    public void testNavigableKeySet() {
        // ----- Scenario 1: underlying map is non‑null -----
        ConcurrentNavigableMap<Integer, String> backingMap = new ConcurrentSkipListMap<>();
        backingMap.put(1, "one");
        backingMap.put(2, "two");
        backingMap.put(3, "three");

        // Explicit type arguments are required for the wrapper constructor
        ConcurrentNavigableMapNullSafe<Integer, String> wrapper =
                new ConcurrentNavigableMapNullSafe<Integer, String>(backingMap);

        // The key set should reflect the backing map's keys
        NavigableSet<Integer> keySet = wrapper.navigableKeySet();
        assertNotNull("Key set must not be null", keySet);
        assertEquals("Key set size must match backing map size", 3, keySet.size());
        assertTrue("Key set must contain 1", keySet.contains(1));
        assertTrue("Key set must contain 2", keySet.contains(2));
        assertTrue("Key set must contain 3", keySet.contains(3));

        // The returned set should be a live view – removing a key removes it from the map
        boolean removed = keySet.remove(2);
        assertTrue("Removing an existing key should return true", removed);
        assertFalse("Key set must no longer contain the removed key", keySet.contains(2));
        assertFalse("Backing map must no longer contain the removed key", backingMap.containsKey(2));
        assertEquals("Key set size must be updated after removal", 2, keySet.size());

        // Adding a new key via the map must be reflected in the key set
        backingMap.put(4, "four");
        assertTrue("Key set must reflect newly added key", keySet.contains(4));
        assertEquals("Key set size must reflect newly added key", 3, keySet.size());

        // ----- Scenario 2: underlying map is null -----
        ConcurrentNavigableMapNullSafe<Integer, String> nullWrapper =
                new ConcurrentNavigableMapNullSafe<Integer, String>(null);

        NavigableSet<Integer> nullKeySet = nullWrapper.navigableKeySet();
        assertNotNull("Key set for null backing map must not be null", nullKeySet);
        assertTrue("Key set for null backing map must be empty", nullKeySet.isEmpty());

        // Operations on the empty set must behave like a normal empty NavigableSet
        assertFalse("Removing from empty set must return false", nullKeySet.remove(99));
        assertFalse("Contains on empty set must return false", nullKeySet.contains(99));
    }
}
