package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveMap_containsKey_7_SDTest {

    @Test
    public void testContainsKey() {
        // Create a CaseInsensitiveMap and populate it with a mix of keys
        CaseInsensitiveMap<Object, String> map = new CaseInsensitiveMap<>();
        map.put("KeyOne", "value1");
        map.put("Another", "value2");
        map.put(null, "nullValue");
        map.put(5, "intValue");

        // String keys should be found regardless of case
        assertTrue("Exact case should be found", map.containsKey("KeyOne"));
        assertTrue("Upper case should be found", map.containsKey("KEYONE"));
        assertTrue("Lower case should be found", map.containsKey("keyone"));
        assertTrue("Mixed case should be found", map.containsKey("kEyOnE"));

        // Another string key, different case
        assertTrue(map.containsKey("another"));
        assertTrue(map.containsKey("ANOTHER"));
        assertTrue(map.containsKey("AnOtHeR"));

        // Non‑existent string key should return false
        assertFalse(map.containsKey("missing"));

        // Null key handling – we inserted a null key, so it should be found
        assertTrue(map.containsKey(null));

        // Non‑string key (Integer) should behave like a normal map
        assertTrue(map.containsKey(5));
        assertTrue(map.containsKey(Integer.valueOf(5)));
        assertFalse(map.containsKey(6));
    }
}
