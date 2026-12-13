package com.cedarsoftware.util;

import com.cedarsoftware.util.MapUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

public class MapUtilities_mapToString_7_SBTest {

    @Test
    public void testMapToString() {
        // 1. Empty map should produce "{}"
        Map<String, String> empty = new HashMap<>();
        assertEquals("{}", MapUtilities.mapToString(empty));

        // 2. Normal map with deterministic iteration order (LinkedHashMap)
        Map<String, Integer> normal = new LinkedHashMap<>();
        normal.put("one", 1);
        normal.put("two", 2);
        assertEquals("{one=1, two=2}", MapUtilities.mapToString(normal));

        // 3. Map that contains a reference to itself as key and/or value
        Map<Object, Object> selfRef = new LinkedHashMap<>();
        selfRef.put(selfRef, "value");
        selfRef.put("key", selfRef);
        // Expected format: {(this Map)=value, key=(this Map)}
        assertEquals("{(this Map)=value, key=(this Map)}", MapUtilities.mapToString(selfRef));
    }
}
