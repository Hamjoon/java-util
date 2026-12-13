package com.cedarsoftware.util.cache;

import org.junit.Test;
import static org.junit.Assert.*;

public class LockingLRUCacheStrategy_containsKey_8_SBDTest {

    @Test
    public void testContainsKey() {
        // Create a cache strategy instance with a modest capacity (the default constructor is not available)
        LockingLRUCacheStrategy<String, Integer> strategy = new LockingLRUCacheStrategy<>(16);

        // The cache should initially report that it does not contain any key
        assertFalse("Cache should not contain a key that was never added",
                strategy.containsKey("missingKey"));

        // Add a mapping and verify that containsKey reports true for that key
        strategy.put("presentKey", 123);
        assertTrue("Cache should contain a key that was added",
                strategy.containsKey("presentKey"));

        // Verify that a different key is still reported as absent
        assertFalse("Cache should not contain a different key",
                strategy.containsKey("anotherKey"));

        // Verify that a null key does not cause an exception and is reported as absent
        try {
            boolean result = strategy.containsKey(null);
            assertFalse("Cache should return false for a null key", result);
        } catch (Exception e) {
            fail("containsKey(null) threw an unexpected exception: " + e);
        }
    }
}
