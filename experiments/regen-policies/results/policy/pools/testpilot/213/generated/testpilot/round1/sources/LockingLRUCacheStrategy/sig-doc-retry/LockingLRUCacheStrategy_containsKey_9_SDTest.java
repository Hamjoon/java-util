package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.ConcurrentHashMapNullSafe;
import org.junit.Test;

import static org.junit.Assert.*;

public class LockingLRUCacheStrategy_containsKey_9_SDTest {

    @Test
    public void testContainsKey() throws Exception {
        // The cache requires an initial capacity – use a small arbitrary value.
        LockingLRUCacheStrategy<Object, Object> cache = new LockingLRUCacheStrategy<>(10);

        // 1. Empty cache – should report false for any key (including null).
        assertFalse("Empty cache must not contain any key", cache.containsKey("anyKey"));
        assertFalse("Empty cache must not contain null key", cache.containsKey(null));

        // 2. Locate the internal map that actually stores the entries.
        //    The implementation uses a ConcurrentHashMapNullSafe field (name may vary).
        java.lang.reflect.Field mapField = null;
        for (java.lang.reflect.Field f : LockingLRUCacheStrategy.class.getDeclaredFields()) {
            if (ConcurrentHashMapNullSafe.class.isAssignableFrom(f.getType())) {
                mapField = f;
                break;
            }
        }
        assertNotNull("Unable to locate the internal ConcurrentHashMapNullSafe field", mapField);
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        ConcurrentHashMapNullSafe<Object, Object> internalMap =
                (ConcurrentHashMapNullSafe<Object, Object>) mapField.get(cache);

        // 3. Insert a key/value pair directly into the internal map.
        internalMap.put("testKey", "testValue");

        // 4. containsKey should now return true for the inserted key.
        assertTrue("Cache should contain the key that was added directly to the internal map",
                cache.containsKey("testKey"));

        // 5. Remove the entry via the internal map and verify containsKey reflects the change.
        internalMap.remove("testKey");
        assertFalse("Cache should no longer contain the key after removal from the internal map",
                cache.containsKey("testKey"));
    }
}
