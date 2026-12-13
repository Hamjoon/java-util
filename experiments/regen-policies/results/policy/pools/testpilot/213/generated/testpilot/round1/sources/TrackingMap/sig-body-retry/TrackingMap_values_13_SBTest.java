package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.Collection;
import java.util.HashMap;

public class TrackingMap_values_13_SBTest {

    @Test
    public void testValues() {
        // Arrange: create a TrackingMap and populate it
        // TrackingMap does not have a no‑arg constructor, so we wrap a regular HashMap.
        TrackingMap<String, Integer> map = new TrackingMap<>(new HashMap<>());
        map.put("a", 1);
        map.put("b", 2);
        map.put("c", 3);

        // Act: obtain the values collection
        Collection<Integer> values = map.values();

        // Assert: basic properties of the values view
        assertNotNull("values() should not return null", values);
        assertEquals("values() size should match map size", 3, values.size());
        assertThat("values() should contain all map values", values,
                Matchers.containsInAnyOrder(1, 2, 3));

        // Assert: the view is backed by the map – removing via the collection removes the entry from the map
        assertTrue("Removing an existing value should succeed", values.remove(2));
        assertFalse("Key 'b' should be removed from the map after value removal", map.containsKey("b"));
        assertEquals("values() size should reflect removal", 2, values.size());
        assertThat("Remaining values should be 1 and 3", values,
                Matchers.containsInAnyOrder(1, 3));

        // Assert: changes to the map are reflected in the values view
        map.put("d", 4);
        assertEquals("values() size should update after map put", 3, values.size());
        assertTrue("Newly added value should appear in the values view", values.contains(4));

        // Assert: the values view does not support addition (behaviour of underlying Map.values())
        try {
            values.add(5);
            fail("Adding to the values collection should throw UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) {
            // expected path
        }
    }
}
