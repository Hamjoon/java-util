package com.cedarsoftware.util;

import com.cedarsoftware.util.MapUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Tests for {@link MapUtilities#mapToString(Map)}.
 */
public class MapUtilities_mapToString_7_SBDTest {

    @Test
    public void testMapToString() {
        // 1. Empty map should produce "{}"
        Map<String, Integer> empty = new LinkedHashMap<>();
        assertEquals("Empty map string representation", "{}", MapUtilities.mapToString(empty));

        // 2. Map with several entries, including null values and a self‑reference
        Map<Object, Object> map = new LinkedHashMap<>();
        map.put("key1", 123);
        map.put("key2", null);
        // Insert the map itself as a value to trigger the "(this Map)" handling
        map.put("self", map);
        // Insert the map itself as a key to trigger the "(this Map)" handling for keys
        map.put(map, "valueForSelfKey");

        // Expected order follows insertion order of LinkedHashMap:
        // key1=123, key2=null, self=(this Map), (this Map)=valueForSelfKey
        String expected = "{key1=123, key2=null, self=(this Map), (this Map)=valueForSelfKey}";
        String actual = MapUtilities.mapToString(map);
        assertEquals("Map with mixed entries string representation", expected, actual);
    }
}
