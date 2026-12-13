package com.cedarsoftware.util;

import com.cedarsoftware.util.MapUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.HashMap;

public class MapUtilities_get_1_SDTest {

    @Test
    public void testGet() {
        // Normal retrieval – key present and value non‑null
        Map<String, String> map = new HashMap<>();
        map.put("a", "value");
        assertEquals("value", MapUtilities.get(map, "a", "default"));

        // Missing key – should return the default value
        assertEquals("default", MapUtilities.get(map, "missing", "default"));

        // Null value – should also return the default value
        map.put("nullKey", null);
        assertEquals("default", MapUtilities.get(map, "nullKey", "default"));

        // Type mismatch – map contains a value of the wrong type.
        // The current implementation returns the default value rather than throwing.
        Map raw = new HashMap();               // raw map to bypass generic type safety
        raw.put("bad", Integer.valueOf(42));   // store an Integer where a String is expected
        @SuppressWarnings("unchecked")
        Map<String, String> badMap = raw;      // cast to the generic type the method expects

        assertEquals("default", MapUtilities.get(badMap, "bad", "default"));
    }
}
