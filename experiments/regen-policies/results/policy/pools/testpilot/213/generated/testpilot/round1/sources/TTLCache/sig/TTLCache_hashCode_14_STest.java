package com.cedarsoftware.util;

import com.cedarsoftware.util.TTLCache;
import org.junit.Test;
import static org.junit.Assert.*;

public class TTLCache_hashCode_14_STest {

    @Test
    public void testHashCode() {
        // Create two caches with identical contents and verify they have the same hashCode
        TTLCache<Object, Object> cache1 = new TTLCache<>();
        cache1.put("key1", "value1");
        cache1.put("key2", 12345);

        TTLCache<Object, Object> cache2 = new TTLCache<>();
        cache2.put("key1", "value1");
        cache2.put("key2", 12345);

        // hashCode should be equal for equal contents
        assertEquals("Caches with identical entries must have equal hashCode", cache1.hashCode(), cache2.hashCode());

        // hashCode must be stable when the cache is not modified
        int stableHash = cache2.hashCode();
        assertEquals("hashCode should be stable across multiple invocations", stableHash, cache2.hashCode());

        // Changing the contents must change the hashCode
        int originalHash = cache1.hashCode();
        cache1.put("key3", "newValue");
        assertNotEquals("hashCode must change after the cache is modified", originalHash, cache1.hashCode());

        // Two different caches (different contents) should preferably have different hashCodes
        TTLCache<Object, Object> cache3 = new TTLCache<>();
        cache3.put("differentKey", "differentValue");
        assertNotEquals("Caches with different entries should not share the same hashCode", cache2.hashCode(), cache3.hashCode());
    }
}
