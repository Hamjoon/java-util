package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.LockingLRUCacheStrategy;
import org.junit.Test;

import java.lang.reflect.Constructor;
import java.util.Map;

import static org.junit.Assert.*;

public class LockingLRUCacheStrategy_equals_14_SBDTest {

    /**
     * Helper that creates a {@link LockingLRUCacheStrategy} instance using reflection.
     * The class in the library provides a constructor that takes an {@code int} (max size)
     * but some versions also expose a no‑arg constructor. This method tries the int‑arg
     * constructor first and falls back to the no‑arg constructor if necessary.
     */
    @SuppressWarnings("unchecked")
    private static LockingLRUCacheStrategy<Object, Object> newCache(int maxSize) {
        try {
            // try (int) constructor
            Constructor<LockingLRUCacheStrategy> ctor = (Constructor<LockingLRUCacheStrategy>) LockingLRUCacheStrategy.class
                    .getDeclaredConstructor(int.class);
            ctor.setAccessible(true);
            return ctor.newInstance(maxSize);
        } catch (NoSuchMethodException e) {
            try {
                // fall back to no‑arg constructor
                Constructor<LockingLRUCacheStrategy> ctor = (Constructor<LockingLRUCacheStrategy>) LockingLRUCacheStrategy.class
                        .getDeclaredConstructor();
                ctor.setAccessible(true);
                return ctor.newInstance();
            } catch (Exception ex) {
                throw new RuntimeException("Unable to instantiate LockingLRUCacheStrategy", ex);
            }
        } catch (Exception e) {
            throw new RuntimeException("Unable to instantiate LockingLRUCacheStrategy", e);
        }
    }

    @Test
    public void testEquals() {
        // create two caches with identical content
        LockingLRUCacheStrategy<Object, Object> cacheA = newCache(10);
        LockingLRUCacheStrategy<Object, Object> cacheB = newCache(10);

        // populate both caches with the same key/value pairs
        cacheA.put("one", 1);
        cacheA.put("two", 2);
        cacheA.put("three", 3);

        cacheB.put("one", 1);
        cacheB.put("two", 2);
        cacheB.put("three", 3);

        // reflexive
        assertTrue("Cache should be equal to itself", cacheA.equals(cacheA));

        // symmetric & content equality
        assertTrue("Caches with identical mappings should be equal (A.equals(B))", cacheA.equals(cacheB));
        assertTrue("Caches with identical mappings should be equal (B.equals(A))", cacheB.equals(cacheA));

        // compare with null and unrelated type
        assertFalse("Cache should not be equal to null", cacheA.equals(null));
        assertFalse("Cache should not be equal to a non‑Map object", cacheA.equals("not a map"));

        // modify one cache and verify inequality
        cacheB.put("four", 4);
        assertFalse("Caches should not be equal after a differing entry is added", cacheA.equals(cacheB));
        assertFalse("Caches should not be equal after a differing entry is added (reverse)", cacheB.equals(cacheA));

        // remove the extra entry to restore equality
        cacheB.remove("four");
        assertTrue("Caches should be equal again after restoring identical content", cacheA.equals(cacheB));

        // ensure that the equals implementation works when the argument is a plain Map
        Map<Object, Object> plainMap = new java.util.HashMap<>();
        plainMap.put("one", 1);
        plainMap.put("two", 2);
        plainMap.put("three", 3);
        assertTrue("Cache should be equal to a plain Map with the same entries", cacheA.equals(plainMap));
        assertTrue("Plain Map should be equal to the cache (Map's equals uses entrySet)", plainMap.equals(cacheA));
    }
}
