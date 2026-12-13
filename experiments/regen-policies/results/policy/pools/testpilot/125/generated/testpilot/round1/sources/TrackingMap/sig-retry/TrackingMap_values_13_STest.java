package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Collection;
import java.util.Iterator;
import java.util.Arrays;
import java.util.HashMap;

public class TrackingMap_values_13_STest {

    @Test
    public void testValues() {
        // Create a TrackingMap and populate it
        // TrackingMap does not have a no‑arg constructor, so we wrap an empty HashMap.
        TrackingMap<String, Integer> map = new TrackingMap<>(new HashMap<>());

        map.put("a", 1);
        map.put("b", 2);
        map.put("c", 3);

        // Obtain the values view
        Collection<Integer> values = map.values();

        // Basic sanity checks
        assertNotNull("values() should never return null", values);
        assertEquals("Initial size of values collection", 3, values.size());
        assertTrue("Values collection should contain all inserted values",
                values.containsAll(Arrays.asList(1, 2, 3)));

        // Removing an entry from the map must be reflected in the values view
        map.remove("b");
        assertEquals("Size after removing a map entry", 2, values.size());
        assertFalse("Removed value should disappear from values view", values.contains(2));

        // Removing via the values collection must affect the underlying map
        Iterator<Integer> it = values.iterator();
        while (it.hasNext()) {
            Integer v = it.next();
            if (v.equals(1)) {
                it.remove(); // should remove key "a" from the map
            }
        }
        assertFalse("Key 'a' should be removed from the map after values.remove()", map.containsKey("a"));
        assertEquals("Size after removing via values iterator", 1, values.size());
        assertTrue("Remaining value should be 3", values.contains(3));

        // Adding a new entry to the map must be reflected in the values view
        map.put("d", 4);
        assertEquals("Size after adding a new entry", 2, values.size());
        assertTrue("Values view should contain the newly added value", values.contains(4));

        // Verify that the values collection reflects the exact current map contents
        assertTrue("Values collection should contain exactly 3 and 4",
                values.containsAll(Arrays.asList(3, 4)) && values.size() == 2);
    }
}
