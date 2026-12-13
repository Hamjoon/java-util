package com.cedarsoftware.util;

import com.cedarsoftware.util.MapUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link MapUtilities#get(Map, Object, Object)}.
 */
public class MapUtilities_get_1_SDUTest {

    @Test
    public void testGet() {
        // Prepare a raw map so we can insert values of any type (including wrong type)
        @SuppressWarnings("unchecked")
        Map rawMap = new HashMap();
        rawMap.put("present", "found");
        rawMap.put("nullValue", null);
        rawMap.put("wrongType", Integer.valueOf(42));

        // 1. Existing key returns the associated value
        String result1 = MapUtilities.get(rawMap, "present", "default");
        assertEquals("found", result1);

        // 2. Missing key returns the supplied default
        String result2 = MapUtilities.get(rawMap, "missing", "default");
        assertEquals("default", result2);

        // 3. Existing key with a null value returns the supplied default
        String result3 = MapUtilities.get(rawMap, "nullValue", "default");
        assertEquals("default", result3);

        // 4. Existing key with a value of the wrong type returns the supplied default
        // MapUtilities.get is designed to fall back to the default when the stored
        // value cannot be cast to the expected type, rather than throwing a
        // ClassCastException.
        String result4 = MapUtilities.get(rawMap, "wrongType", "default");
        assertEquals("default", result4);
    }
}
