package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.LockingLRUCacheStrategy;
import org.junit.Test;
import static org.junit.Assert.*;

public class LockingLRUCacheStrategy_containsKey_8_SBTest {

    @Test
    public void testContainsKey() {
        // Create a cache with a small max size – the exact size is not important for this test.
        LockingLRUCacheStrategy<String, Integer> cache = new LockingLRUCacheStrategy<>(5);

        // 1. Empty cache – should not contain any key.
        assertFalse("Cache should not contain a key that was never added", cache.containsKey("alpha"));

        // 2. After putting a key/value pair, containsKey must return true.
        cache.put("alpha", 42);
        assertTrue("Cache should contain the key after it has been put", cache.containsKey("alpha"));

        // 3. Removing the key should make containsKey return false again.
        cache.remove("alpha");
        assertFalse("Cache should not contain the key after it has been removed", cache.containsKey("alpha"));

        // 4. Verify that a null key is handled gracefully (ConcurrentHashMapNullSafe treats null as absent).
        //    The method should simply return false and not throw an exception.
        try {
            assertFalse("Cache should not contain a null key", cache.containsKey(null));
        } catch (Exception e) {
            fail("containsKey(null) threw an unexpected exception: " + e);
        }

        // 5. Ensure that containsKey works for a different key type (String vs Integer) when the cache is raw.
        //    This also confirms that the method does not depend on the generic type at runtime.
        @SuppressWarnings("unchecked")
        LockingLRUCacheStrategy rawCache = new LockingLRUCacheStrategy(3);
        rawCache.put(123, "value");
        assertTrue("Raw cache should contain the integer key", rawCache.containsKey(123));
        assertFalse("Raw cache should not contain an unrelated key", rawCache.containsKey(999));
    }
}
