package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;

import static org.junit.Assert.*;

public class CompactMap_get_6_SDTest {

    @Test
    public void testGet() {
        // Create a CompactMap and populate it with several entries,
        // including a key that maps to a null value.
        CompactMap<String, Integer> map = new CompactMap<>();
        map.put("one", 1);
        map.put("two", 2);
        map.put("nullValue", null);

        // 1. Normal lookup – key is present and value is non‑null.
        assertEquals("Value for key \"one\" should be 1", Integer.valueOf(1), map.get("one"));
        assertEquals("Value for key \"two\" should be 2", Integer.valueOf(2), map.get("two"));

        // 2. Lookup for a key that is present but maps to null.
        assertNull("Value for key \"nullValue\" should be null", map.get("nullValue"));

        // 3. Lookup for a key that is not present at all.
        assertNull("Value for missing key should be null", map.get("missing"));

        // 4. Ensure that passing a key of a different type does not throw
        // an exception and simply returns null (standard Map contract).
        assertNull("Lookup with a key of wrong type should return null", map.get(123));

        // 5. Verify that get does not mutate the map – size should stay the same.
        assertEquals("Map size should remain unchanged after get operations", 3, map.size());
    }
}
