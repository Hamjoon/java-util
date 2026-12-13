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
        // The string should contain the map's class name and the keys/values we added.
        assertThat(simpleStr, Matchers.containsString(simple.getClass().getSimpleName()));
        assertThat(simpleStr, Matchers.containsString("alpha"));
        assertThat(simpleStr, Matchers.containsString("A"));
        assertThat(simpleStr, Matchers.containsString("beta"));
        assertThat(simpleStr, Matchers.containsString("B"));

        // ----- 2. Nested map (map containing another map) -----
        Map<String, Object> inner = new HashMap<>();
        inner.put("innerKey", "innerValue");

        Map<String, Object> outer = new HashMap<>();
        outer.put("outerKey", inner);
        outer.put("number", 42);

        String nestedStr = MapUtilities.getMapStructureString(outer);
        assertNotNull("Result for nested map should never be null", nestedStr);
        // Verify that both outer and inner keys/values appear in the output.
        assertThat(nestedStr, Matchers.containsString("outerKey"));
        assertThat(nestedStr, Matchers.containsString("innerKey"));
        assertThat(nestedStr, Matchers.containsString("innerValue"));
        assertThat(nestedStr, Matchers.containsString("number"));
        assertThat(nestedStr, Matchers.containsString("42"));
        // The output should also indicate that a map is present inside another map.
        assertThat(nestedStr, Matchers.containsString(inner.getClass().getSimpleName()));

        // ----- 3. Empty map -----
        Map<String, String> empty = new HashMap<>();
        String emptyStr = MapUtilities.getMapStructureString(empty);
        assertNotNull("Result for empty map should never be null", emptyStr);
        // At minimum the class name should be present; we don't assert a particular format.
        assertThat(emptyStr, Matchers.containsString(empty.getClass().getSimpleName()));
    }
}
