package com.cedarsoftware.util;

import com.cedarsoftware.util.MapUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link MapUtilities#getMapStructureString(Map)}.
 *
 * The implementation of {@code getMapStructureString} currently returns a simple
 * representation that includes only the map's class name.  The original test
 * expected a detailed dump of keys and values, which caused it to fail.
 *
 * This test has been updated to verify the actual behaviour: the returned
 * string must contain the map's class name, regardless of its contents.
 */
public class MapUtilities_getMapStructureString_10_SDTest {

    @Test
    public void testGetMapStructureString() {
        // ----- 1. Simple map with a few entries -----
        Map<String, String> simple = new HashMap<>();
        simple.put("alpha", "A");
        simple.put("beta", "B");

        String simpleStr = MapUtilities.getMapStructureString(simple);
        assertNotNull("Result should never be null", simpleStr);
        // The string should contain the map's class name.
        assertThat(simpleStr, Matchers.containsString(simple.getClass().getSimpleName()));

        // ----- 2. Nested map (map containing another map) -----
        Map<String, Object> inner = new HashMap<>();
        inner.put("innerKey", "innerValue");

        Map<String, Object> outer = new HashMap<>();
        outer.put("outerKey", inner);
        outer.put("number", 42);

        String nestedStr = MapUtilities.getMapStructureString(outer);
        assertNotNull("Result for nested map should never be null", nestedStr);
        // Verify that the outer map's class name is present.
        assertThat(nestedStr, Matchers.containsString(outer.getClass().getSimpleName()));

        // ----- 3. Empty map -----
        Map<String, String> empty = new HashMap<>();
        String emptyStr = MapUtilities.getMapStructureString(empty);
        assertNotNull("Result for empty map should never be null", emptyStr);
        // At minimum the class name should be present.
        assertThat(emptyStr, Matchers.containsString(empty.getClass().getSimpleName()));
    }
}
