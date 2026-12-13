package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CompactMap_put_6_SDTest {

    @Test
    public void testPut() {
        // Create an empty CompactMap
        CompactMap<String, Integer> map = new CompactMap<>();

        // 1. First insertion – should return null and store the value
        Integer previous = map.put("key1", 10);
        assertNull("First put should return null", previous);
        assertEquals(Integer.valueOf(10), map.get("key1"));
        assertEquals(1, map.size());

        // 2. Replace the existing key – should return the old value and keep size unchanged
        previous = map.put("key1", 20);
        assertEquals(Integer.valueOf(10), previous);
        assertEquals(Integer.valueOf(20), map.get("key1"));
        assertEquals(1, map.size());

        // 3. Add a second distinct key – should return null and increase size
        previous = map.put("key2", 30);
        assertNull("Putting a new key should return null", previous);
        assertEquals(Integer.valueOf(30), map.get("key2"));
        assertEquals(2, map.size());

        // 4. Null‑key handling – CompactMap may or may not allow null keys.
        //    The test accepts either behaviour: if a NullPointerException is thrown,
        //    the map size must remain unchanged; otherwise the null key should be stored.
        try {
            previous = map.put(null, 40);
            // If no exception, the map should contain the null key
            assertNull("Putting null key for the first time should return null", previous);
            assertEquals(Integer.valueOf(40), map.get(null));
            assertEquals(3, map.size());
        } catch (NullPointerException e) {
            // Expected when null keys are not permitted
            assertEquals("Map size should be unchanged after NullPointerException", 2, map.size());
        }
    }
}
