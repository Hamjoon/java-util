package com.cedarsoftware.util;

import com.cedarsoftware.util.MapUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Map;

public class MapUtilities_mapOf_10_STest {

    @Test
    public void testMapOf() {
        // Arrange – three distinct key/value pairs
        String k1 = "one";
        Integer v1 = 1;
        String k2 = "two";
        Integer v2 = 2;
        String k3 = "three";
        Integer v3 = 3;

        // Act – create the map using the utility method
        Map<String, Integer> result = MapUtilities.mapOf(k1, v1, k2, v2, k3, v3);

        // Assert – basic contract checks
        assertNotNull("Resulting map should not be null", result);
        assertEquals("Map should contain exactly three entries", 3, result.size());

        // Verify each entry is present
        assertThat(result, Matchers.hasEntry(k1, v1));
        assertThat(result, Matchers.hasEntry(k2, v2));
        assertThat(result, Matchers.hasEntry(k3, v3));

        // Optional: confirm insertion order (MapUtilities returns a LinkedHashMap in the current implementation)
        assertEquals("First key should be the first inserted", k1, result.keySet().iterator().next());
    }
}
