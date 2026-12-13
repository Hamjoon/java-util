package com.cedarsoftware.util.cache;

import org.junit.Test;
import static org.junit.Assert.*;

public class ThreadedLRUCacheStrategy_hashCode_14_SBTest {

    @Test
    public void testHashCode() {
        // ThreadedLRUCacheStrategy does not have a no‑arg constructor; provide a reasonable max size.
        ThreadedLRUCacheStrategy<String, String> cache = new ThreadedLRUCacheStrategy<>(5);

        // Put a single entry into the cache. Using a single entry guarantees a deterministic order
        // for the hashCode calculation because the iteration over a single‑element map is unambiguous.
        String key = "testKey";
        String value = "testValue";
        cache.put(key, value);

        // Manually compute the expected hash code using the same algorithm as ThreadedLRUCacheStrategy#hashCode()
        int expectedHash = 1;
        expectedHash = 31 * expectedHash + (key == null ? 0 : key.hashCode());
        expectedHash = 31 * expectedHash + (value == null ? 0 : value.hashCode());

        // Verify that the cache's hashCode matches the manually computed value
        assertEquals(
                "Hash code should match the manually calculated value for a single entry",
                expectedHash,
                cache.hashCode()
        );

        // Adding a second entry should change the hash code; we verify that the hash code is different.
        cache.put("anotherKey", "anotherValue");
        assertNotEquals(
                "Hash code should change after adding a different entry",
                expectedHash,
                cache.hashCode()
        );
    }
}
