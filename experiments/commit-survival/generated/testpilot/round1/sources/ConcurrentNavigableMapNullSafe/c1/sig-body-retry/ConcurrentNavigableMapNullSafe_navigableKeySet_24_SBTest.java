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
public class ConcurrentNavigableMapNullSafe_navigableKeySet_24_SBTest {

    @Test
    public void testNavigableKeySet() {
        // Arrange – create a real ConcurrentNavigableMap and wrap it.
        ConcurrentSkipListMap<Integer, String> backingMap = new ConcurrentSkipListMap<>();
        backingMap.put(10, "ten");
        backingMap.put(20, "twenty");

        // Explicitly specify the generic type arguments for the wrapper to avoid inference issues.
        ConcurrentNavigableMapNullSafe<Integer, String> map =
                new ConcurrentNavigableMapNullSafe<Integer, String>(backingMap);

        // Act – obtain the navigable key set.
        NavigableSet<Integer> keySet = map.navigableKeySet();

        // Assert – the set is non‑null and contains the expected keys.
        assertNotNull("navigableKeySet() must not return null", keySet);
        assertThat("Key set should contain the inserted keys", keySet,
                Matchers.containsInAnyOrder(10, 20));

        // The returned set must be a live view of the map.
        // Removing a key via the set removes it from the map.
        assertTrue("Removing an existing key via the set should succeed", keySet.remove(10));
        assertFalse("Map should no longer contain the removed key", map.containsKey(10));

        // Adding a new entry to the map must be reflected in the key set.
        map.put(30, "thirty");
        assertTrue("Key set should reflect newly added keys", keySet.contains(30));

        // Verify ordering semantics of NavigableSet.
        assertEquals("First (lowest) key should be 20 after removal of 10",
                Integer.valueOf(20), keySet.first());
        assertEquals("Last (highest) key should be 30",
                Integer.valueOf(30), keySet.last());
    }
}
