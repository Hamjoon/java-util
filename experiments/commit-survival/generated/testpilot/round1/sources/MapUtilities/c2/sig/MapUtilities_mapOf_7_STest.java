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

        // The map should be mutable – we can add an entry
        map.put("one", 1);
        assertEquals("Map should contain one entry after put", 1, map.size());
        assertEquals("Value for key 'one' should be 1", Integer.valueOf(1), map.get("one"));

        // Each call should return a new instance
        Map<String, Integer> anotherMap = MapUtilities.mapOf();
        assertNotSame("Each call to mapOf() should return a distinct map instance", map, anotherMap);
        assertTrue("Second map should also be empty", anotherMap.isEmpty());

        // Verify the returned object is a Map
        assertThat("Returned object should be an instance of java.util.Map", map, Matchers.instanceOf(Map.class));
    }
}
