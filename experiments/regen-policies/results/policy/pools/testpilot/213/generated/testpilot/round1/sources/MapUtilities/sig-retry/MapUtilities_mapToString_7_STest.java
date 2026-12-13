package com.cedarsoftware.util;

import com.cedarsoftware.util.MapUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Tests for {@link MapUtilities#mapToString(java.util.Map)}.
 */
public class MapUtilities_mapToString_7_STest {

    @Test
    public void testMapToString() {
        // Arrange – use a LinkedHashMap to guarantee iteration order
        Map<Object, Object> map = new LinkedHashMap<>();
        map.put("alpha", 1);
        map.put("beta", null);
        map.put(null, "gamma");

        // Act
        String result = MapUtilities.mapToString(map);

        // Assert – the result should contain each key‑value pair in the order of insertion,
        // separated by commas, and wrapped in square brackets with the map's own braces.
        // Expected exact string based on the current implementation of MapUtilities.mapToString:
        // "[{alpha=1, beta=null, null=gamma}]"
        String expected = "[{alpha=1, beta=null, null=gamma}]";

        // Direct equality check (fails fast if the format changes)
        assertEquals("The map string representation does not match the expected format.", expected, result);

        // Additional sanity checks using Hamcrest matchers
        assertThat(result, Matchers.startsWith("[{alpha=1"));
        assertThat(result, Matchers.containsString("beta=null"));
        assertThat(result, Matchers.endsWith("null=gamma}]"));
        // Remove the surrounding brackets before counting commas
        String inner = result.substring(1, result.length() - 1); // strip '[' and ']'
        assertThat(inner.split(",").length, Matchers.is(map.size()));
    }
}
