package com.cedarsoftware.util;

import com.cedarsoftware.util.MapUtilities;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.*;

public class MapUtilities_mapOf_7_STest {

    @Test
    public void testMapOf_isImmutableAndDistinctInstances() {
        // First map instance – verify it is non‑null, empty and immutable
        Map<String, Integer> map1 = MapUtilities.mapOf();
        assertNotNull("mapOf() should not return null", map1);
        assertTrue("New map should be empty", map1.isEmpty());

        // Verify that the map is unmodifiable
        assertThrows("Attempting to modify the map should throw UnsupportedOperationException",
                UnsupportedOperationException.class,
                () -> map1.put("one", 1));

        // Second map instance – should be a distinct object and also start empty
        Map<String, Integer> map2 = MapUtilities.mapOf();
        assertNotNull("Second call to mapOf() should not return null", map2);
        assertNotSame("Each call to mapOf() should return a new map instance", map1, map2);
        assertTrue("Second map should be empty initially", map2.isEmpty());

        // Verify that the second map is also unmodifiable
        assertThrows("Second map should also be immutable",
                UnsupportedOperationException.class,
                () -> map2.put("two", 2));

        // Verify generic type inference works for a different type signature
        Map<Integer, String> map3 = MapUtilities.mapOf();
        assertNotNull("Generic map should not be null", map3);
        assertTrue("Generic map should be empty initially", map3.isEmpty());

        // And it should be immutable as well
        assertThrows("Generic map should be immutable",
                UnsupportedOperationException.class,
                () -> map3.put(42, "answer"));
    }
}
