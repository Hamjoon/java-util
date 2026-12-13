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

        // 4. Existing key with a value of the wrong type should throw a ClassCastException
        try {
            // The map is declared as raw, so the generic type T is inferred as String here.
            // The stored value is an Integer, which should cause a ClassCastException.
            MapUtilities.get(rawMap, "wrongType", "default");
            fail("Expected a ClassCastException because the stored value is not of the expected type.");
        } catch (ClassCastException expected) {
            // expected path – test passes
        }
    }
}
