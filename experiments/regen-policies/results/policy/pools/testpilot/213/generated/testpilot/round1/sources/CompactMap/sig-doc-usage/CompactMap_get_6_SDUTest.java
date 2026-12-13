package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CompactMap_get_6_SDUTest {

    @Test
    public void testGet() {
        // Create a CompactMap and populate it with diverse entries
        CompactMap<String, Integer> map = new CompactMap<>();

        // Normal entry
        map.put("one", 1);
        // Entry with a null value
        map.put("nullValue", null);
        // Entry with a null key (CompactMap supports null keys)
        map.put(null, 99);

        // 1. Existing key returns the associated value
        assertEquals("Value for key \"one\" should be 1", Integer.valueOf(1), map.get("one"));

        // 2. Missing key returns null
        assertNull("Missing key should return null", map.get("missing"));

        // 3. Null key returns its associated value
        assertEquals("Value for null key should be 99", Integer.valueOf(99), map.get(null));

        // 4. Key that maps to null still returns null, but the key is present
        assertNull("Key that maps to null should return null", map.get("nullValue"));
        assertTrue("Map should contain the key that maps to null", map.containsKey("nullValue"));
    }
}
