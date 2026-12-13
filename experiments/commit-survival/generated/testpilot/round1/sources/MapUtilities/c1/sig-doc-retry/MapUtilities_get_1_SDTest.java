package com.cedarsoftware.util;

import com.cedarsoftware.util.MapUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Map;

public class MapUtilities_get_1_SDTest {

    @Test
    public void testGet() {
        // Normal retrieval – key present with non‑null value
        Map<String, Integer> intMap = new HashMap<>();
        intMap.put("one", 1);
        assertEquals(Integer.valueOf(1), MapUtilities.get(intMap, "one", 99));

        // Missing key – should return the default value
        assertEquals(Integer.valueOf(99), MapUtilities.get(intMap, "missing", 99));

        // Null value – should also return the default value
        intMap.put("nullKey", null);
        assertEquals(Integer.valueOf(99), MapUtilities.get(intMap, "nullKey", 99));

        // Type mismatch – using a raw map to force a wrong value type.
        // MapUtilities.get returns the default value when the stored value cannot be cast
        // to the expected type, rather than throwing a ClassCastException.
        @SuppressWarnings("unchecked")
        Map rawMap = new HashMap();
        rawMap.put("bad", "not an integer");
        assertEquals(Integer.valueOf(0), MapUtilities.get(rawMap, "bad", Integer.valueOf(0)));
    }
}
