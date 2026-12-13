package com.cedarsoftware.util;

import com.cedarsoftware.util.MapUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.Map;

/**
 * Tests for {@link MapUtilities#mapOf(Object, Object, Object, Object)}.
 */
public class MapUtilities_mapOf_9_STest {

    @Test
    public void testMapOf() {
        // Normal case – two distinct keys
        Map<String, Integer> map = MapUtilities.mapOf("first", 10, "second", 20);
        assertNotNull("Returned map should not be null", map);
        assertEquals("Map should contain exactly two entries", 2, map.size());
        assertTrue("Map should contain key 'first'", map.containsKey("first"));
        assertTrue("Map should contain key 'second'", map.containsKey("second"));
        assertEquals("Value for 'first' should be 10", Integer.valueOf(10), map.get("first"));
        assertEquals("Value for 'second' should be 20", Integer.valueOf(20), map.get("second"));

        // Verify iteration order (LinkedHashMap semantics are typical for mapOf)
        assertThat("Iteration order should be insertion order",
                map.keySet(), Matchers.contains("first", "second"));

        // Edge case – duplicate key, second value should win
        Map<String, Integer> dupKeyMap = MapUtilities.mapOf("dup", 1, "dup", 2);
        assertNotNull("Returned map for duplicate keys should not be null", dupKeyMap);
        assertEquals("Map with duplicate keys should contain a single entry", 1, dupKeyMap.size());
        assertEquals("Value for duplicate key should be the second argument", Integer.valueOf(2), dupKeyMap.get("dup"));
    }
}
