package com.cedarsoftware.util;

import com.cedarsoftware.util.TTLCache;
import org.junit.Test;
import static org.junit.Assert.*;

public class TTLCache_put_1_STest {

    @Test
    public void testPut() {
        // Create a TTLCache with a generous TTL so entries do not expire during the test
        TTLCache<String, String> cache = new TTLCache<>(10_000L); // 10 seconds TTL

        // 1. Inserting a new key should return null and make the value retrievable
        String previous = cache.put("key1", "value1");
        assertNull("First insertion should return null", previous);
        assertEquals("value1", cache.get("key1"));
        assertEquals(1, cache.size());

        // 2. Inserting the same key with a different value should return the old value
        String previous2 = cache.put("key1", "value2");
        assertEquals("Second insertion should return the previous value", "value1", previous2);
        assertEquals("value2", cache.get("key1"));
        assertEquals(1, cache.size());

        // 3. Adding a second distinct key behaves like a normal map put
        String previous3 = cache.put("key2", "valueA");
        assertNull("First insertion of a new key should return null", previous3);
        assertEquals("valueA", cache.get("key2"));
        assertEquals(2, cache.size());
    }
}
