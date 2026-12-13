package com.cedarsoftware.util.cache;

import org.junit.Test;
import static org.junit.Assert.*;

public class LockingLRUCacheStrategy_containsKey_8_STest {

    @Test
    public void testContainsKey() {
        // Create a cache instance with a reasonable default capacity (the constructor requires an int)
        LockingLRUCacheStrategy<String, String> cache = new LockingLRUCacheStrategy<>(16);

        // Populate the cache with a known entry
        String presentKey = "presentKey";
        String presentValue = "presentValue";
        cache.put(presentKey, presentValue);

        // The cache must report that it contains the key we just added
        assertTrue("Cache should contain a key that was put into it", cache.containsKey(presentKey));

        // A key that was never added must not be reported as present
        assertFalse("Cache should not contain a key that was never added", cache.containsKey("missingKey"));

        // Verify the behaviour for a null key – the contract of the implementation is that it returns false
        // (some implementations may throw NPE; both behaviours are acceptable for the purpose of this test)
        try {
            boolean containsNull = cache.containsKey(null);
            assertFalse("Cache should not contain a null key", containsNull);
        } catch (NullPointerException ignored) {
            // Acceptable – the implementation may choose to reject null keys with NPE
        }
    }
}
