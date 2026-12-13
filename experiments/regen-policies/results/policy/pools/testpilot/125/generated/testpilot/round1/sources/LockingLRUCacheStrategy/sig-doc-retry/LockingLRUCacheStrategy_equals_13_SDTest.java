package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.ConcurrentHashMapNullSafe;
import org.junit.Test;

import static org.junit.Assert.*;

public class LockingLRUCacheStrategy_equals_13_SDTest {

    @Test
    public void testEquals() {
        // Create two caches with the same max size and empty underlying maps
        LockingLRUCacheStrategy<String, String> cache1 =
                new LockingLRUCacheStrategy<>(5, new ConcurrentHashMapNullSafe<String, String>());
        LockingLRUCacheStrategy<String, String> cache2 =
                new LockingLRUCacheStrategy<>(5, new ConcurrentHashMapNullSafe<String, String>());

        // Both caches are empty – they should be equal
        assertTrue("Empty caches with same configuration must be equal", cache1.equals(cache2));
        assertTrue("Equality must be symmetric", cache2.equals(cache1));
        assertTrue("Cache must be equal to itself", cache1.equals(cache1));

        // Populate both caches with identical entries
        cache1.put("key1", "value1");
        cache1.put("key2", "value2");
        cache2.put("key1", "value1");
        cache2.put("key2", "value2");

        // Now they should still be equal
        assertTrue("Caches with identical mappings must be equal", cache1.equals(cache2));
        assertTrue("Equality must be symmetric after population", cache2.equals(cache1));

        // Change one cache – add an extra entry
        cache2.put("key3", "value3");

        // They must no longer be equal
        assertFalse("Caches with different mappings must not be equal", cache1.equals(cache2));
        assertFalse("Symmetric inequality must hold", cache2.equals(cache1));

        // Equality against null must be false
        assertFalse("Cache must not be equal to null", cache1.equals(null));

        // Equality against an object of a different type must be false
        assertFalse("Cache must not be equal to an unrelated type", cache1.equals("some string"));
    }
}
