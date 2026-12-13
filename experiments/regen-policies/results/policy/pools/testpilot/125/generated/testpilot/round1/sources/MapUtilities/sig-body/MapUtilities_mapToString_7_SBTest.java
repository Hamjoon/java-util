package com.cedarsoftware.util;

import com.cedarsoftware.util.MapUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Map;
import java.util.LinkedHashMap;

public class MapUtilities_mapToString_7_SBTest {

    @Test
    public void testMapToString() {
        // 1. Empty map should produce "{}"
        Map<String, Integer> empty = new LinkedHashMap<>();
        assertEquals("{}", MapUtilities.mapToString(empty));

        // 2. Normal map – order is preserved by LinkedHashMap
        Map<String, Integer> normal = new LinkedHashMap<>();
        normal.put("a", 1);
        normal.put("b", 2);
        assertEquals("{a=1, b=2}", MapUtilities.mapToString(normal));

        // 3. Self‑referential map – key or value equal to the map itself is rendered as "(this Map)"
        Map<Object, Object> self = new LinkedHashMap<>();
        self.put(self, "value");
        self.put("key", self);
        // Expected order matches insertion order of LinkedHashMap
        assertEquals("{(this Map)=value, key=(this Map)}", MapUtilities.mapToString(self));
    }
}
