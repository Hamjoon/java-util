package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.ConcurrentHashMapNullSafe;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class LockingLRUCacheStrategy_equals_14_SBDUTest {

    @Test
    public void testEquals() throws Exception {
        // create two independent caches
        LockingLRUCacheStrategy cache1 = newInstance();
        LockingLRUCacheStrategy cache2 = newInstance();

        // populate both with identical data
        cache1.put("key1", "value1");
        cache1.put("key2", 42);
        cache2.put("key1", "value1");
        cache2.put("key2", 42);

        // reflexive: object equals itself
        assertTrue(cache1.equals(cache1));

        // symmetric: two caches with the same mappings are equal
        assertTrue(cache1.equals(cache2));
        assertTrue(cache2.equals(cache1));

        // equality with a plain Map that has the same entries
        Map<Object, Object> plainMap = new HashMap<>();
        plainMap.put("key1", "value1");
        plainMap.put("key2", 42);
        assertTrue(cache1.equals(plainMap));

        // a cache with a different mapping must not be equal
        cache2.put("extra", "different");
        assertFalse(cache1.equals(cache2));

        // any non‑Map object must return false
        assertFalse(cache1.equals("not a map"));
    }

    /**
     * Creates a new instance of {@link LockingLRUCacheStrategy}.
     * Tries a no‑arg constructor first; if unavailable, falls back to a constructor
     * that accepts a {@link ConcurrentHashMapNullSafe}.
     */
    private static LockingLRUCacheStrategy newInstance() throws Exception {
        try {
            // Prefer a public no‑arg constructor
            return LockingLRUCacheStrategy.class.getDeclaredConstructor().newInstance();
        } catch (NoSuchMethodException e) {
            // Fallback to a constructor that takes a ConcurrentHashMapNullSafe
            java.lang.reflect.Constructor<?> ctor =
                    LockingLRUCacheStrategy.class.getDeclaredConstructor(ConcurrentHashMapNullSafe.class);
            ctor.setAccessible(true);
            return (LockingLRUCacheStrategy) ctor.newInstance(new ConcurrentHashMapNullSafe<>());
        }
    }
}
