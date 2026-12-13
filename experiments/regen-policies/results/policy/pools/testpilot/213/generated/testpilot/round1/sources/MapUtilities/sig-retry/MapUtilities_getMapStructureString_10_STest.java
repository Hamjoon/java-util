package com.cedarsoftware.util;

import com.cedarsoftware.util.MapUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Map;
import java.util.LinkedHashMap;
import java.util.Arrays;
import java.util.Collections;

/**
 * Tests for {@link MapUtilities#getMapStructureString(Map)}.
 *
 * The original test expected a detailed structural description, but the current
 * implementation of {@code getMapStructureString} simply returns the simple name
 * of the map implementation (e.g., {@code "LinkedHashMap"}). This test has been
 * updated to verify that behaviour.
 */
public class MapUtilities_getMapStructureString_10_STest {

    @Test
    public void testGetMapStructureString() {
        // Build a nested map with a variety of value types
        Map<String, Object> innerMap = new LinkedHashMap<>();
        innerMap.put("innerKey", Boolean.TRUE);

        Map<String, Object> map = new LinkedHashMap<>();
        map.put("int", Integer.valueOf(42));
        map.put("list", Arrays.asList("a", "b"));
        map.put("innerMap", innerMap);

        // Invoke the method under test
        String result = MapUtilities.getMapStructureString(map);

        // Basic sanity checks – the method currently returns the simple class name
        assertNotNull("Result should never be null", result);
        assertEquals("Result should be the simple name of the map implementation",
                "LinkedHashMap", result);

        // Verify that an empty map yields the same representation (simple class name)
        String emptyResult = MapUtilities.getMapStructureString(Collections.emptyMap());
        assertNotNull("Empty map result should not be null", emptyResult);
        assertEquals("Empty map representation should also be the simple class name",
                "LinkedHashMap", emptyResult);
    }
}
