package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractConcurrentNullSafeMap_put_10_SUTest {

    @Test
    public void testPut() {
        // Use a concrete implementation of AbstractConcurrentNullSafeMap
        CompactMap<String, String> map = new CompactMap<>();

        // 1. First insertion – should return null (no previous value)
        assertNull("First put should return null", map.put("key1", "value1"));
        assertEquals("value1", map.get("key1"));

        // 2. Second insertion with same key – should return the previous value
        assertEquals("Previous value should be returned", "value1", map.put("key1", "value2"));
        assertEquals("value2", map.get("key1"));

        // 3. Null key – the map is null‑safe and throws IllegalArgumentException for null keys
        try {
            map.put(null, "someValue");
            fail("Expected IllegalArgumentException when key is null");
        } catch (IllegalArgumentException ignored) {
            // expected behaviour
        }

        // 4. Null value – the map is null‑safe and throws IllegalArgumentException for null values
        try {
            map.put("anotherKey", null);
            fail("Expected IllegalArgumentException when value is null");
        } catch (IllegalArgumentException ignored) {
            // expected behaviour
        }
    }
}
