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
        // TrackingMap does not have a no‑arg constructor, so we wrap an empty HashMap.
        TrackingMap<String, Integer> map = new TrackingMap<>(new HashMap<>());

        map.put("alpha", 10);
        map.put("beta", 20);
        map.put("gamma", 30);

        // Retrieve the values collection
        Collection<Integer> values = map.values();

        // Verify that the collection contains exactly the values we put in (order not guaranteed)
        assertThat(values, Matchers.containsInAnyOrder(10, 20, 30));

        // The collection should be backed by the map – adding a new entry to the map
        // must be reflected in the values collection.
        map.put("delta", 40);
        assertTrue(values.contains(40));
        assertEquals(4, values.size());

        // Removing an element via the collection's iterator must remove the corresponding entry from the map.
        Iterator<Integer> it = values.iterator();
        while (it.hasNext()) {
            Integer val = it.next();
            if (val.equals(20)) {
                it.remove(); // should remove the entry with key "beta"
                break;
            }
        }

        // Verify that the map no longer contains the removed entry
        assertFalse(map.containsKey("beta"));
        assertFalse(values.contains(20));
        assertEquals(3, values.size());

        // Finally, ensure that clearing the values collection clears the map
        values.clear();
        assertTrue(map.isEmpty());
        assertTrue(values.isEmpty());
    }
}
