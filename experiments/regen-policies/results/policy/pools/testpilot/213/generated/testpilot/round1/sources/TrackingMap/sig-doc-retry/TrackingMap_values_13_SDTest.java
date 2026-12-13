package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.Collection;
import java.util.HashMap;

/**
 * Tests the {@link TrackingMap#values()} method.
 */
public class TrackingMap_values_13_SDTest {

    @Test
    public void testValues() {
        // Create a TrackingMap and populate it with some entries.
        // TrackingMap does not have a no‑arg constructor, so we wrap a regular HashMap.
        TrackingMap<String, Integer> map = new TrackingMap<>(new HashMap<>());

        map.put("a", 1);
        map.put("b", 2);
        map.put("c", 3);

        // Obtain the values view
        Collection<Integer> values = map.values();

        // Basic sanity checks
        assertNotNull("values() should not return null", values);
        assertEquals("Initial size of values collection must match map size", 3, values.size());
        assertThat("Values collection should contain the inserted values",
                values, Matchers.containsInAnyOrder(1, 2, 3));

        // Adding a new entry to the map must be reflected in the values view
        map.put("d", 4);
        assertEquals("Values collection must reflect new entry added to the map", 4, values.size());
        assertThat("Values collection should now contain the new value",
                values, Matchers.containsInAnyOrder(1, 2, 3, 4));

        // Removing a value via the collection view must remove the corresponding entry from the map
        boolean removed = values.remove(2);
        assertTrue("Removing a value via the collection should succeed", removed);
        assertFalse("Map must no longer contain the key associated with the removed value", map.containsKey("b"));
        assertEquals("Map size must decrease after removal through values view", 3, map.size());
        assertEquals("Values collection size must decrease after removal", 3, values.size());
        assertThat("Values collection should reflect the removal",
                values, Matchers.not(Matchers.hasItem(2)));

        // Clearing the collection view must clear the underlying map
        values.clear();
        assertTrue("Map must be empty after clearing the values view", map.isEmpty());
        assertTrue("Values collection must be empty after clear()", values.isEmpty());
    }
}
