package com.cedarsoftware.util.cache;

import org.junit.Test;
import static org.junit.Assert.*;

public class ThreadedLRUCacheStrategy_hashCode_14_SBTest {

    /**
     * The {@code ThreadedLRUCacheStrategy} does not provide a no‑arg constructor.
     * It requires an initial capacity (the maximum number of entries the cache can hold).
     * The tests below instantiate the cache with a modest capacity (10) and verify
     * that the {@code hashCode()} implementation behaves consistently:
     * <ul>
     *   <li>Two caches containing identical key/value pairs must produce the same hash code.</li>
     *   <li>Caches with different contents must produce different hash codes.</li>
     *   <li>The cache can handle {@code null} keys and values without throwing an exception,
     *       and its hash code is still well‑defined.</li>
     * </ul>
     */
    @Test
    public void testHashCode() {
        // ------------------------------------------------------------
        // 1) Cache with a single non‑null entry
        // ------------------------------------------------------------
        ThreadedLRUCacheStrategy<String, Integer> cache = new ThreadedLRUCacheStrategy<>(10);
        cache.put("key", 123);
        int hashNonNull = cache.hashCode();

        // ------------------------------------------------------------
        // 2) Another cache with the same entry – hash codes must match
        // ------------------------------------------------------------
        ThreadedLRUCacheStrategy<String, Integer> cacheCopy = new ThreadedLRUCacheStrategy<>(10);
        cacheCopy.put("key", 123);
        assertEquals("Identical caches should have identical hash codes",
                hashNonNull, cacheCopy.hashCode());

        // ------------------------------------------------------------
        // 3) Cache with a different entry – hash codes must differ
        // ------------------------------------------------------------
        ThreadedLRUCacheStrategy<String, Integer> differentCache = new ThreadedLRUCacheStrategy<>(10);
        differentCache.put("different", 456);
        assertNotEquals("Different caches should not have the same hash code",
                hashNonNull, differentCache.hashCode());

        // ------------------------------------------------------------
        // 4) Cache containing a null key and a null value – should not throw
        // ------------------------------------------------------------
        ThreadedLRUCacheStrategy<String, Integer> nullCache = new ThreadedLRUCacheStrategy<>(10);
        nullCache.put(null, null);
        // The hash code must be computed without throwing an exception.
        // It is sufficient to verify that it is a valid int and, for sanity,
        // that it differs from the hash code of a cache with a non‑null entry.
        int hashNull = nullCache.hashCode();
        assertNotEquals("Cache with null key/value should have a different hash code",
                hashNonNull, hashNull);
    }
}
