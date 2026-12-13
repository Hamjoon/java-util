package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.ThreadedLRUCacheStrategy;
import org.junit.Test;
import static org.junit.Assert.*;

public class ThreadedLRUCacheStrategy_put_3_SUTest {

    @Test
    public void testPut() {
        // Create a cache instance with a reasonable capacity (the constructor requires a size argument)
        ThreadedLRUCacheStrategy<String, String> cache = new ThreadedLRUCacheStrategy<>(10);

        // 1. Inserting a new key should return null (no previous value)
        assertNull("First insertion should return null", cache.put("key1", "value1"));

        // Verify that the value is now retrievable
        assertEquals("value1", cache.get("key1"));

        // 2. Inserting a second key should also return null
        assertNull("Second insertion should return null", cache.put("key2", "value2"));
        assertEquals("value2", cache.get("key2"));

        // 3. Overwriting an existing key should return the previous value
        String previous = cache.put("key1", "newValue1");
        assertEquals("Previous value should be returned on overwrite", "value1", previous);

        // Verify that the new value is stored
        assertEquals("newValue1", cache.get("key1"));

        // 4. Ensure that other entries remain unaffected
        assertEquals("value2", cache.get("key2"));

        // 5. Adding a null value should be allowed and return the previous value (if any)
        String prevForNull = cache.put("key2", null);
        assertEquals("Previous value should be returned when putting null", "value2", prevForNull);
        assertNull("The value associated with key2 should now be null", cache.get("key2"));
    }
}
