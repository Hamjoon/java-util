package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.ConcurrentHashMapNullSafe;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class LockingLRUCacheStrategy_isEmpty_7_STest {

    /**
     * Retrieves the internal {@link ConcurrentHashMapNullSafe} used by {@link LockingLRUCacheStrategy}
     * to store cache entries.  The field name may differ between library versions (e.g. "map",
     * "cache", "store", …) or be declared in a superclass, so we search the class hierarchy for the
     * first field whose type matches {@code ConcurrentHashMapNullSafe}.
     *
     * @param cache the cache instance
     * @return the internal map
     * @throws ReflectiveOperationException if the map cannot be located
     */
    @SuppressWarnings("unchecked")
    private static ConcurrentHashMapNullSafe<Object, Object> getInternalMap(LockingLRUCacheStrategy cache)
            throws ReflectiveOperationException {
        Class<?> cls = cache.getClass();
        while (cls != null) {
            for (Field f : cls.getDeclaredFields()) {
                if (ConcurrentHashMapNullSafe.class.isAssignableFrom(f.getType())) {
                    f.setAccessible(true);
                    return (ConcurrentHashMapNullSafe<Object, Object>) f.get(cache);
                }
            }
            cls = cls.getSuperclass();
        }
        throw new NoSuchFieldException("Unable to locate internal ConcurrentHashMapNullSafe in " + cache.getClass());
    }

    @Test
    public void testIsEmpty() throws Exception {
        // Create a cache with a small max‑size (the exact value is not important for this test)
        LockingLRUCacheStrategy cache = new LockingLRUCacheStrategy(2);

        // Initially the cache must be empty
        assertTrue("Cache should be empty right after construction", cache.isEmpty());

        // Obtain the internal map that actually stores the entries.
        ConcurrentHashMapNullSafe<Object, Object> internalMap = getInternalMap(cache);

        // Add a single entry directly into the internal map.
        internalMap.put("key", "value");

        // Now the cache must report that it is not empty.
        assertFalse("Cache should report non‑empty after an entry is added", cache.isEmpty());

        // Remove the entry.
        internalMap.remove("key");

        // After removal the cache should be empty again.
        assertTrue("Cache should be empty after the last entry is removed", cache.isEmpty());
    }
}
