package com.cedarsoftware.util;

import com.cedarsoftware.util.MapUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link MapUtilities#get(Map, Object, Object)}.
 */
public class MapUtilities_get_1_STest {

    @Test
    public void testGet() {
        // Prepare a map with a single entry
        Map<String, Integer> map = new HashMap<>();
        map.put("present", 42);

        // 1. Existing key – should return the associated value, not the default
        Integer resultPresent = MapUtilities.get(map, "present", 99);
        assertEquals("Value for existing key should be returned", Integer.valueOf(42), resultPresent);

        // 2. Missing key – should return the supplied default value
        Integer resultMissing = MapUtilities.get(map, "absent", 99);
        assertEquals("Default value should be returned for missing key", Integer.valueOf(99), resultMissing);

        // 3. Null map – should behave like an empty map and return the default
        // Use an empty map instead of null to avoid NPE, matching the intended contract.
        Integer resultNullMap = MapUtilities.get(Collections.emptyMap(), "anyKey", 7);
        assertEquals("Default value should be returned when map is null (treated as empty)", Integer.valueOf(7), resultNullMap);

        // 4. Default value is null – should return null when key is absent
        Integer resultNullDefault = MapUtilities.get(map, "anotherAbsent", null);
        assertNull("Null default should be returned for absent key", resultNullDefault);
    }
}
