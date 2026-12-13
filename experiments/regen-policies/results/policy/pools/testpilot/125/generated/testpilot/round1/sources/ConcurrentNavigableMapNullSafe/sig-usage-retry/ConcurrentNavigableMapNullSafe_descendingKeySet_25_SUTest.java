package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.NavigableSet;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.concurrent.ConcurrentNavigableMap;

public class ConcurrentNavigableMapNullSafe_descendingKeySet_25_SUTest {

    @Test
    public void testDescendingKeySet() {
        // Create a backing ConcurrentNavigableMap and wrap it with the null‑safe wrapper
        ConcurrentNavigableMap<Integer, String> backing = new ConcurrentSkipListMap<>();
        // Explicit generic type arguments are required for the constructor call
        ConcurrentNavigableMapNullSafe<Integer, String> map = new ConcurrentNavigableMapNullSafe<Integer, String>(backing);

        // Populate the map
        map.put(1, "one");
        map.put(2, "two");
        map.put(3, "three");

        // Obtain the descending key set view
        NavigableSet<Integer> descKeys = map.descendingKeySet();

        // Verify the size matches the original map
        assertEquals("Descending key set size should match map size", map.size(), descKeys.size());

        // Verify the order is strictly descending: 3, 2, 1
        assertThat("Descending keys should be in reverse order",
                descKeys, Matchers.contains(3, 2, 1));

        // Verify that the first() and last() of the descending set correspond to map.lastKey() and map.firstKey()
        assertEquals("First element of descending set should be map.lastKey()", map.lastKey(), descKeys.first());
        assertEquals("Last element of descending set should be map.firstKey()", map.firstKey(), descKeys.last());

        // Remove an element via the descending set and ensure it disappears from the original map
        boolean removed = descKeys.remove(2);
        assertTrue("Removing key 2 via descendingKeySet should succeed", removed);
        assertFalse("Map should no longer contain key 2 after removal", map.containsKey(2));
        assertFalse("Descending set should no longer contain key 2 after removal", descKeys.contains(2));
        assertEquals("Map size should decrease after removal", 2, map.size());

        // Add a new key via the original map and ensure the descending set reflects it in correct order
        map.put(4, "four");
        assertTrue("Descending set should contain newly added key 4", descKeys.contains(4));
        assertThat("Descending set should now be ordered 4,3,1",
                descKeys, Matchers.contains(4, 3, 1));
    }
}
