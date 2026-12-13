// Use this package and copy the imports your test needs.
package com.cedarsoftware.util;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// com.cedarsoftware.util.TrackingMap
// public int size()
public class TrackingMap_size_6_STest {

    @Test
    public void testSize() {
        // Create an empty TrackingMap and verify its initial size
        TrackingMap<String, Integer> map = new TrackingMap<>();
        assertEquals("Initial size should be 0", 0, map.size());

        // Add a single entry and verify size increments
        map.put("one", 1);
        assertEquals("Size after one put", 1, map.size());

        // Add more entries and verify cumulative size
        map.put("two", 2);
        map.put("three", 3);
        assertEquals("Size after three puts", 3, map.size());

        // Overwrite an existing key – size should remain unchanged
        map.put("one", 10);
        assertEquals("Size after overwriting existing key", 3, map.size());

        // Remove a key and verify size decrements
        map.remove("two");
        assertEquals("Size after removing a key", 2, map.size());

        // Clear the map and verify size returns to zero
        map.clear();
        assertEquals("Size after clear", 0, map.size());
    }
}
