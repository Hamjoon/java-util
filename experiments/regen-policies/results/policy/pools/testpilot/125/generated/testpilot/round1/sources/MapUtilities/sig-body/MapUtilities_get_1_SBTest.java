package com.cedarsoftware.util;

import com.cedarsoftware.util.MapUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.HashMap;

public class MapUtilities_get_1_SBTest {

    @Test
    public void testGet() {
        // Prepare a map with various scenarios
        Map<String, String> map = new HashMap<>();
        map.put("present", "value");
        map.put("nullValue", null); // explicit null entry

        // 1. Key present with non‑null value → should return the stored value
        String result1 = MapUtilities.get(map, "present", "default");
        assertEquals("value", result1);

        // 2. Key present with null value → should return the default
        String result2 = MapUtilities.get(map, "nullValue", "default");
        assertEquals("default", result2);

        // 3. Key absent → should return the default
        String result3 = MapUtilities.get(map, "missing", "default");
        assertEquals("default", result3);

        // 4. Default itself is null and key is absent → should return null
        String result4 = MapUtilities.get(map, "missingAgain", null);
        assertNull(result4);

        // 5. Default is null but key maps to a non‑null value → should return the value
        String result5 = MapUtilities.get(map, "present", null);
        assertEquals("value", result5);
    }
}
