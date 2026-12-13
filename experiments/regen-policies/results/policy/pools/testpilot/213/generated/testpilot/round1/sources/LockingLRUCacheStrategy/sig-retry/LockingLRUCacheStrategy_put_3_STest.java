package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.LockingLRUCacheStrategy;
import org.junit.Test;
import static org.junit.Assert.*;

public class LockingLRUCacheStrategy_put_3_STest {

    @Test
    public void testPut() {
        // Create a cache instance with a reasonable capacity (e.g., 16 entries).
        // The LockingLRUCacheStrategy does not have a no‑arg constructor, so we
        // must supply a capacity (or any other required arguments) explicitly.
        LockingLRUCacheStrategy<String, String> cache = new LockingLRUCacheStrategy<>(16);

        // 1. Inserting a new key should return null (no previous value) and the value must be retrievable.
        String previous = cache.put("key1", "value1");
        assertNull("First insertion should return null", previous);
        assertEquals("value1", cache.get("key1"));

        // 2. Inserting the same key again should return the old value and replace it.
        previous = cache.put("key1", "value2");
        assertEquals("Previous value should be returned on replacement", "value1", previous);
        assertEquals("New value should replace the old one", "value2", cache.get("key1"));

        // 3. Adding additional keys should not affect existing entries.
        cache.put("key2", "valueA");
        cache.put("key3", "valueB");
        assertEquals("value2", cache.get("key1"));
        assertEquals("valueA", cache.get("key2"));
        assertEquals("valueB", cache.get("key3"));
    }
}
