package com.cedarsoftware.util;

import com.cedarsoftware.util.TTLCache;
import org.junit.Test;
import static org.junit.Assert.*;

public class TTLCache_put_1_STest {

    @Test
    public void testPut() {
        // Create a TTLCache with a generous TTL so expiration does not interfere with the test.
        TTLCache<String, Integer> cache = new TTLCache<>(10_000); // 10 seconds TTL

        // First insertion should return null (no previous value) and store the value.
        assertNull("First put should return null when the key is absent", cache.put("key1", 100));
        assertEquals("Cache should contain the newly inserted value", Integer.valueOf(100), cache.get("key1"));

        // Second insertion with the same key should return the previous value and replace it.
        Integer previous = cache.put("key1", 200);
        assertEquals("Second put should return the previous value associated with the key", Integer.valueOf(100), previous);
        assertEquals("Cache should now contain the updated value", Integer.valueOf(200), cache.get("key1"));

        // Inserting a different key should also return null.
        assertNull("Putting a new key should return null", cache.put("key2", 300));
        assertEquals("Cache should contain the second key's value", Integer.valueOf(300), cache.get("key2"));
    }
}
