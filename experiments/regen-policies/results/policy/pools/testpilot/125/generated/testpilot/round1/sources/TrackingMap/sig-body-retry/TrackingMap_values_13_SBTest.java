package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.Collection;
import java.util.Iterator;
import java.util.HashMap;

public class TrackingMap_values_13_SBTest {

    @Test
    public void testValues() {
        // Create a TrackingMap and populate it.
        // TrackingMap does not have a no‑arg constructor, so we wrap a regular HashMap.
        TrackingMap<String, Integer> map = new TrackingMap<>(new HashMap<>());

        map.put("a", 1);
        map.put("b", 2);
        map.put("c", 3);

        // Obtain the values collection
        Collection<Integer> values = map.values();

        // Basic assertions on size and content
        assertNotNull("values() should not return null", values);
        assertEquals("Initial size of values collection", 3, values.size());
        assertThat("Values should contain 1,2,3 in any order",
                values, Matchers.containsInAnyOrder(1, 2, 3));

        // Adding a new entry to the map should be reflected in the values view
        map.put("d", 4);
        assertEquals("Size after adding entry to map", 4, values.size());
        assertTrue("Values view should contain newly added value 4", values.contains(4));

        // Removing an element via the values collection iterator should remove the entry from the map
        Iterator<Integer> it = values.iterator();
        while (it.hasNext()) {
            Integer val = it.next();
            if (val.equals(2)) {
                it.remove(); // should remove the entry with key "b"
                break;
            }
        }

        // Verify that the map no longer contains the key associated with the removed value
        assertFalse("Map should no longer contain key 'b' after removal via values iterator", map.containsKey("b"));
        assertEquals("Size after removal via values iterator", 3, values.size());
        assertThat("Values should now contain 1,3,4", values, Matchers.containsInAnyOrder(1, 3, 4));

        // Ensure that the values collection is a live view: clearing it clears the map
        values.clear();
        assertTrue("Map should be empty after clearing values collection", map.isEmpty());
        assertTrue("Values collection should be empty after clear()", values.isEmpty());
    }
}
