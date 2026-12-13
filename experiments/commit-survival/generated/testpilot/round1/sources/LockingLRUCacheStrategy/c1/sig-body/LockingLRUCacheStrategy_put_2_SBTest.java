package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.LockingLRUCacheStrategy;
import org.junit.Test;
import static org.junit.Assert.*;

public class LockingLRUCacheStrategy_put_2_SBTest {

    @Test
    public void testPut() {
        // Create a cache with capacity 2
        LockingLRUCacheStrategy<String, String> cache = new LockingLRUCacheStrategy<>(2);

        // 1. Insert first entry – should return null (no previous value)
        String ret1 = cache.put("A", "Alpha");
        assertNull("First insertion should return null", ret1);
        assertEquals("Alpha", cache.get("A"));

        // 2. Insert second entry – also should return null
        String ret2 = cache.put("B", "Beta");
        assertNull("Second insertion should return null", ret2);
        assertEquals("Beta", cache.get("B"));

        // 3. Update existing entry – should return the new value
        String ret3 = cache.put("A", "Alpha-Updated");
        assertEquals("Updating existing key should return the new value", "Alpha-Updated", ret3);
        assertEquals("Alpha-Updated", cache.get("A"));
        // B should still be present
        assertEquals("Beta", cache.get("B"));

        // 4. Insert third entry – capacity is 2, so the least‑recently‑used entry (B) must be evicted
        String ret4 = cache.put("C", "Gamma");
        assertNull("Insertion that causes eviction should return null", ret4);
        assertEquals("Gamma", cache.get("C"));
        // A was most recently used (just updated), so it must still be present
        assertEquals("Alpha-Updated", cache.get("A"));
        // B should have been evicted
        assertNull("Least‑recently‑used entry should have been evicted", cache.get("B"));

        // 5. Verify cache size never exceeds capacity
        // (We use reflection to peek at the internal map size because the public API does not expose size)
        try {
            java.lang.reflect.Field cacheField = LockingLRUCacheStrategy.class.getDeclaredField("cache");
            cacheField.setAccessible(true);
            @SuppressWarnings("unchecked")
            ConcurrentHashMapNullSafe<String, ?> internalMap = (ConcurrentHashMapNullSafe<String, ?>) cacheField.get(cache);
            assertEquals("Cache size should not exceed its capacity", 2, internalMap.size());
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Reflection failed to access internal cache map: " + e);
        }
    }
}
