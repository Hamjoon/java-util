package com.cedarsoftware.util;

import com.cedarsoftware.util.MapUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.Map;

public class MapUtilities_mapOf_7_STest {

    @Test
    public void testMapOf() {
        // Obtain a map from the utility method
        Map<String, Integer> map = MapUtilities.mapOf();

        // The map should never be null
        assertNotNull("mapOf() returned null", map);

        // It should be empty initially
        assertTrue("New map should be empty", map.isEmpty());

        // The map returned by MapUtilities.mapOf() is expected to be immutable.
        // Verify that attempting to modify it throws UnsupportedOperationException.
        try {
            map.put("one", 1);
            fail("Expected UnsupportedOperationException when modifying the map returned by mapOf()");
        } catch (UnsupportedOperationException expected) {
            // expected – the map is immutable
        }

        // Each call should return an empty map; they may be the same instance,
        // but they must be equal and empty.
        Map<String, Integer> anotherMap = MapUtilities.mapOf();
        assertNotNull("Second call to mapOf() returned null", anotherMap);
        assertTrue("Second map should also be empty", anotherMap.isEmpty());
        assertEquals("Both maps should be equal (both empty)", map, anotherMap);

        // Verify the returned object is a Map
        assertThat("Returned object should be an instance of java.util.Map", map,
                Matchers.instanceOf(Map.class));
    }
}
