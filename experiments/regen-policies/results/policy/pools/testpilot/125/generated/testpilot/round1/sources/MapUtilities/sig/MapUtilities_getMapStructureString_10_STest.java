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
public class MapUtilities_getMapStructureString_10_STest {

    @Test
    public void testGetMapStructureString() {
        // Build a nested map structure:
        // outer = { "a"=1, "b"=inner }
        // inner = { "c"=2 }
        Map<String, Object> inner = new HashMap<>();
        inner.put("c", 2);

        Map<String, Object> outer = new HashMap<>();
        outer.put("a", 1);
        outer.put("b", inner);

        // Invoke the method under test
        String result = MapUtilities.getMapStructureString(outer);

        // Basic sanity checks
        assertNotNull("Result should never be null", result);
        // The string should contain the outer keys
        assertThat(result, Matchers.containsString("a"));
        assertThat(result, Matchers.containsString("b"));
        // The string should contain the inner key
        assertThat(result, Matchers.containsString("c"));
        // The string should mention the concrete map implementation used
        assertThat(result, Matchers.containsString(HashMap.class.getName()));
    }
}
