package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.LockingLRUCacheStrategy;
import com.cedarsoftware.util.ConcurrentHashMapNullSafe;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.*;

public class LockingLRUCacheStrategy_putAll_4_SDTest {

    @Test
    public void testPutAll() {
        // -----------------------------------------------------------------
        // 1. Normal putAll – entries are stored and can be retrieved.
        // -----------------------------------------------------------------
        LockingLRUCacheStrategy<String, Integer> cache = new LockingLRUCacheStrategy<>(2);
        Map<String, Integer> firstMap = new ConcurrentHashMapNullSafe<>();
        firstMap.put("a", 1);
        firstMap.put("b", 2);

        cache.putAll(firstMap);

        assertEquals(Integer.valueOf(1), cache.get("a"));
        assertEquals(Integer.valueOf(2), cache.get("b"));
        assertEquals(2, cache.size());

        // -----------------------------------------------------------------
        // 2. putAll that exceeds the cache capacity – LRU eviction occurs.
        // -----------------------------------------------------------------
        Map<String, Integer> secondMap = new ConcurrentHashMapNullSafe<>();
        secondMap.put("c", 3);
        secondMap.put("d", 4);
        secondMap.put("e", 5);   // three entries, capacity is only two

        cache.putAll(secondMap);

        // Cache size must never exceed the configured maximum.
        assertEquals(2, cache.size());

        // At least one of the original keys ("a" or "b") must have been evicted.
        boolean containsA = cache.containsKey("a");
        boolean containsB = cache.containsKey("b");
        assertFalse("Both original keys should not still be present after eviction", containsA && containsB);

        // The newly added keys must be present (the two most‑recently used).
        assertTrue("Key 'd' should be present after putAll", cache.containsKey("d"));
        assertTrue("Key 'e' should be present after putAll", cache.containsKey("e"));

        // -----------------------------------------------------------------
        // 3. Null argument – should throw NullPointerException.
        // -----------------------------------------------------------------
        try {
            cache.putAll(null);
            fail("Expected NullPointerException when putAll is called with null");
        } catch (NullPointerException expected) {
            // expected behaviour
        }
    }
}
