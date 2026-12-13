package com.cedarsoftware.util.cache;

import org.junit.Test;
import static org.junit.Assert.*;

public class LockingLRUCacheStrategy_equals_13_SDUTest {

    @Test
    public void testEquals() {
        // Create two independent caches with the same capacity
        LockingLRUCacheStrategy<String, String> cache1 = new LockingLRUCacheStrategy<>(5);
        LockingLRUCacheStrategy<String, String> cache2 = new LockingLRUCacheStrategy<>(5);

        // 1. Both empty caches should be equal (reflexive & symmetric)
        assertTrue(cache1.equals(cache2));
        assertTrue(cache2.equals(cache1));

        // 2. Adding an entry to only one cache breaks equality
        cache1.put("key", "value");
        assertFalse(cache1.equals(cache2));
        assertFalse(cache2.equals(cache1));

        // 3. Adding the same entry to the second cache restores equality
        cache2.put("key", "value");
        assertTrue(cache1.equals(cache2));
        assertTrue(cache2.equals(cache1));

        // 4. Adding a different entry to one cache makes them unequal again
        cache2.put("otherKey", "otherValue");
        assertFalse(cache1.equals(cache2));
        assertFalse(cache2.equals(cache1));

        // 5. Equality must return false for null and for objects of other types
        assertFalse(cache1.equals(null));
        assertFalse(cache1.equals("not a cache"));
    }
}
