package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.ThreadedLRUCacheStrategy;
import org.junit.Test;

import java.util.Arrays;
import java.util.Set;

import static org.junit.Assert.*;

public class ThreadedLRUCacheStrategy_keySet_11_STest {

    @Test
    public void testKeySet() {
        // The ThreadedLRUCacheStrategy constructor expects both a maximum size and a
        // concurrency level.  A concurrency level of 1 is sufficient for this single‑threaded test.
        ThreadedLRUCacheStrategy<String, Integer> cache = new ThreadedLRUCacheStrategy<>(3, 1);

        // Populate the cache.
        cache.put("a", 1);
        cache.put("b", 2);
        cache.put("c", 3);

        // Verify that keySet reflects the inserted keys.
        Set<String> keys = cache.keySet();
        assertEquals("keySet should contain three entries", 3, keys.size());
        assertTrue("keySet should contain 'a'", keys.contains("a"));
        assertTrue("keySet should contain 'b'", keys.contains("b"));
        assertTrue("keySet should contain 'c'", keys.contains("c"));
        assertTrue("keySet should contain exactly the inserted keys",
                keys.containsAll(Arrays.asList("a", "b", "c")));

        // Access 'a' to make it most‑recently used.
        cache.get("a");

        // Insert a fourth entry – this should evict the least‑recently used entry ('b').
        cache.put("d", 4);

        Set<String> keysAfterEviction = cache.keySet();
        assertEquals("After eviction, keySet should still contain three entries", 3, keysAfterEviction.size());
        assertTrue("Key 'a' should still be present (most recently used)", keysAfterEviction.contains("a"));
        assertTrue("Key 'c' should still be present", keysAfterEviction.contains("c"));
        assertTrue("Key 'd' should be present (newly added)", keysAfterEviction.contains("d"));
        assertFalse("Key 'b' should have been evicted", keysAfterEviction.contains("b"));

        // Remove a key explicitly and verify the view updates.
        cache.remove("c");
        Set<String> keysAfterRemoval = cache.keySet();
        assertEquals("After removal, keySet should contain two entries", 2, keysAfterRemoval.size());
        assertFalse("Key 'c' should no longer be present after removal", keysAfterRemoval.contains("c"));
        assertTrue("Key 'a' should still be present", keysAfterRemoval.contains("a"));
        assertTrue("Key 'd' should still be present", keysAfterRemoval.contains("d"));
    }
}
