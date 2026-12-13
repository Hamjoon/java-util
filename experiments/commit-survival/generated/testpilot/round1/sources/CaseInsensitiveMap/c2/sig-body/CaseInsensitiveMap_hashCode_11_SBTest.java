package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Map;

public class CaseInsensitiveMap_hashCode_11_SBTest {

    @Test
    public void testHashCode() {
        // Create a CaseInsensitiveMap and populate it with several entries,
        // including keys that differ only by case to verify case‑insensitivity.
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("One", 1);
        map.put("two", 2);
        map.put("THREE", 3);
        // This should replace the previous entry for "One" because the key is case‑insensitive.
        map.put("one", 10);

        // Compute the expected hash code using the same algorithm as the implementation.
        int expected = 0;
        for (Map.Entry<String, Integer> entry : map.entrySet()) {
            Object key = entry.getKey();
            int hKey = (key == null) ? 0 : key.hashCode();
            Object value = entry.getValue();
            int hValue = (value == null) ? 0 : value.hashCode();
            expected += hKey ^ hValue;
        }

        // Verify that the map's hashCode matches the expected value.
        assertEquals("Hash code should match the sum of key^value for each entry", expected, map.hashCode());

        // Additional sanity check: two maps with the same logical content (ignoring key case order)
        // must produce identical hash codes.
        CaseInsensitiveMap<String, Integer> map2 = new CaseInsensitiveMap<>();
        map2.put("THREE", 3);
        map2.put("ONE", 10);   // same logical key as "One"/"one"
        map2.put("Two", 2);
        assertEquals("Two maps with identical entries must have the same hash code", map.hashCode(), map2.hashCode());
    }
}
