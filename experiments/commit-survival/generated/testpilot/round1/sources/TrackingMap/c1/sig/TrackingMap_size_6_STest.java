// Use this package and copy the imports your test needs.
package com.cedarsoftware.util;

// com.cedarsoftware.util.TrackingMap
// public int size()
import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class TrackingMap_size_6_STest {

    @Test
    public void testSize() {
        // Create an empty TrackingMap and verify initial size
        TrackingMap<String, Integer> map = new TrackingMap<>();
        assertEquals(0, map.size());

        // Add first entry and verify size increments
        map.put("a", 1);
        assertEquals(1, map.size());

        // Add second entry and verify size increments again
        map.put("b", 2);
        assertEquals(2, map.size());

        // Updating an existing key should NOT change the size
        map.put("a", 10);
        assertEquals(2, map.size());

        // Removing a key should decrement the size
        map.remove("b");
        assertEquals(1, map.size());

        // Clearing the map should reset size to zero
        map.clear();
        assertEquals(0, map.size());
    }
}
