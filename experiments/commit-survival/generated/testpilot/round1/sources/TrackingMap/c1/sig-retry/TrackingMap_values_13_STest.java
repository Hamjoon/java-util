package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Collection;
import java.util.Iterator;
import java.util.HashMap;

/**
 * Tests for {@link TrackingMap#values()}.
 */
public class TrackingMap_values_13_STest {

    @Test
    public void testValues() {
        // Create a TrackingMap and populate it.
        // TrackingMap does not have a no‑arg constructor, so we supply an empty backing map.
        TrackingMap<String, Integer> map = new TrackingMap<>(new HashMap<>());

        map.put("alpha", 10);
        map.put("beta", 20);

        // Obtain the values collection
        Collection<Integer> values = map.values();

        // The collection should contain exactly the values we put in, order is not guaranteed
        assertThat(values, Matchers.containsInAnyOrder(10, 20));
        assertEquals(2, values.size());

        // Adding a new entry to the map must be reflected in the values collection
        map.put("gamma", 30);
        assertTrue(values.contains(30));
        assertEquals(3, values.size());

        // Removing an entry via the values collection must remove the corresponding key/value from the map
        Iterator<Integer> it = values.iterator();
        while (it.hasNext()) {
            Integer v = it.next();
            if (v.equals(20)) {
                it.remove(); // should remove the entry "beta" -> 20 from the map
            }
        }

        // Verify that the map no longer contains the removed entry
        assertFalse(map.containsKey("beta"));
        assertFalse(map.containsValue(20));

        // The values collection must also reflect the removal
        assertThat(values, Matchers.not(Matchers.hasItem(20)));
        assertEquals(2, values.size());

        // Finally, clear the map via the values collection and ensure both are empty
        values.clear();
        assertTrue(map.isEmpty());
        assertTrue(values.isEmpty());
    }
}
