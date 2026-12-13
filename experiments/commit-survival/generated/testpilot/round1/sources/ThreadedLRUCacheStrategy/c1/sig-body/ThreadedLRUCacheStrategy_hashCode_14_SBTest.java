package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.ThreadedLRUCacheStrategy;
import org.junit.Test;
import static org.junit.Assert.*;

public class ThreadedLRUCacheStrategy_hashCode_14_SBTest {

    @Test
    public void testHashCode() {
        // ------------------------------------------------------------
        // 1) Verify hashCode with a single non‑null entry
        // ------------------------------------------------------------
        ThreadedLRUCacheStrategy<String, Integer> cache = new ThreadedLRUCacheStrategy<>();
        cache.put("key", 123);                     // add one entry

        // Manually compute the expected hash code using the same algorithm
        int expected = 1;
        expected = 31 * expected + "key".hashCode();          // key contribution
        expected = 31 * expected + Integer.valueOf(123).hashCode(); // value contribution

        assertEquals("Hash code with a non‑null key/value pair is incorrect", expected, cache.hashCode());

        // ------------------------------------------------------------
        // 2) Verify hashCode with a single entry where both key and value are null
        // ------------------------------------------------------------
        ThreadedLRUCacheStrategy<String, Integer> nullCache = new ThreadedLRUCacheStrategy<>();
        nullCache.put(null, null);               // add one entry with nulls

        int expectedNull = 1;
        expectedNull = 31 * expectedNull + 0;    // key is null → contributes 0
        expectedNull = 31 * expectedNull + 0;    // value is null → contributes 0

        assertEquals("Hash code with null key and null value is incorrect", expectedNull, nullCache.hashCode());

        // ------------------------------------------------------------
        // 3) Verify that two caches with identical contents produce the same hash code
        // ------------------------------------------------------------
        ThreadedLRUCacheStrategy<String, Integer> cacheCopy = new ThreadedLRUCacheStrategy<>();
        cacheCopy.put("key", 123);
        assertEquals("Identical caches should have identical hash codes", cache.hashCode(), cacheCopy.hashCode());

        // ------------------------------------------------------------
        // 4) Verify that different contents produce different hash codes
        // ------------------------------------------------------------
        ThreadedLRUCacheStrategy<String, Integer> differentCache = new ThreadedLRUCacheStrategy<>();
        differentCache.put("different", 456);
        assertNotEquals("Different caches should not have the same hash code", cache.hashCode(), differentCache.hashCode());
    }
}
