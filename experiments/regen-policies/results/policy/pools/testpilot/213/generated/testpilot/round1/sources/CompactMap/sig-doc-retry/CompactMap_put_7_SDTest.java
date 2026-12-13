package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CompactMap_put_7_SDTest {

    @Test
    public void testPut() {
        // Create an empty CompactMap
        CompactMap<String, Integer> map = new CompactMap<>();

        // 1. Inserting a new key should return null and store the value
        assertNull("First insertion must return null", map.put("key1", 10));
        assertEquals(Integer.valueOf(10), map.get("key1"));

        // 2. Inserting the same key again should return the previous value
        Integer previous = map.put("key1", 20);
        assertEquals("Second insertion must return the old value", Integer.valueOf(10), previous);
        assertEquals(Integer.valueOf(20), map.get("key1"));

        // 3. Size must reflect only distinct keys
        assertEquals("Map size should be 1 after replacing an existing key", 1, map.size());

        // 4. Adding a different key increases the size
        assertNull(map.put("key2", 30));
        assertEquals(Integer.valueOf(30), map.get("key2"));
        assertEquals("Map size should be 2 after adding a second distinct key", 2, map.size());

        // 5. CompactMap permits null keys – verify that behavior
        assertNull("Putting a null key for the first time should return null", map.put(null, 40));
        assertEquals(Integer.valueOf(40), map.get(null));
        assertEquals("Map size should be 3 after adding a null key", 3, map.size());

        // 6. Re‑putting a null key should return the previous value
        Integer prevNull = map.put(null, 50);
        assertEquals("Re‑putting a null key should return the previous value", Integer.valueOf(40), prevNull);
        assertEquals(Integer.valueOf(50), map.get(null));
        assertEquals("Map size should remain 3 after updating the null key", 3, map.size());
    }
}
