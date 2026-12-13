package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Collection;
import java.util.Arrays;

public class TrackingMap_values_13_SBTest {

    @Test
    public void testValues() {
        // Create a TrackingMap and populate it
        TrackingMap<String, Integer> map = new TrackingMap<String, Integer>();
        map.put("a", 1);
        map.put("b", 2);
        map.put("c", 3);

        // Obtain the values collection
        Collection<Integer> values = map.values();

        // Basic sanity checks
        assertNotNull("values() should not return null", values);
        assertEquals("values() size should match map size", 3, values.size());
        assertTrue("values() should contain all inserted values",
                values.containsAll(Arrays.asList(1, 2, 3)));

        // Verify that the collection is backed by the map (remove via collection)
        boolean removed = values.remove(2);
        assertTrue("Removing a value via the collection should succeed", removed);
        assertFalse("Map should no longer contain the removed value", map.containsValue(2));
        assertEquals("Map size should decrease after removal via collection", 2, map.size());
        assertFalse("Values collection should reflect the removal", values.contains(2));

        // Verify that changes to the map are reflected in the values collection
        map.put("d", 4);
        assertTrue("Values collection should reflect newly added map entry", values.contains(4));
        assertEquals("Values collection size should update after map put", 3, values.size());

        // Verify that removal from the map is reflected in the values collection
        map.remove("a");
        assertFalse("Values collection should reflect removal of a map entry", values.contains(1));
        assertEquals("Values collection size should update after map removal", 2, values.size());
    }
}
