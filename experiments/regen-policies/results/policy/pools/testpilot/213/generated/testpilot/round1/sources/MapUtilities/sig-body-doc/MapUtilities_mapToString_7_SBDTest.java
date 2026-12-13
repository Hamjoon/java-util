package com.cedarsoftware.util;

import com.cedarsoftware.util.MapUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Tests for {@link MapUtilities#mapToString(Map)}.
 */
public class MapUtilities_mapToString_7_SBDTest {

    @Test
    public void testMapToString() {
        // 1. Empty map should produce "{}"
        Map<String, String> empty = new HashMap<>();
        assertEquals("{}", MapUtilities.mapToString(empty));

        // 2. Map with normal entries, a self‑reference as a key and a self‑reference as a value.
        //    LinkedHashMap is used to guarantee iteration order.
        LinkedHashMap<Object, Object> map = new LinkedHashMap<>();
        map.put("key1", "value1");                     // normal entry
        map.put(map, "valueForSelfKey");               // key is the map itself
        map.put("keyForSelfValue", map);               // value is the map itself

        String result = MapUtilities.mapToString(map);
        String expected = "{key1=value1, (this Map)=valueForSelfKey, keyForSelfValue=(this Map)}";

        assertEquals(expected, result);
    }
}
