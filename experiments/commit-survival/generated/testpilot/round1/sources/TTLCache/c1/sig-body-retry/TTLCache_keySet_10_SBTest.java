package com.cedarsoftware.util;

import com.cedarsoftware.util.TTLCache;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Set;
import java.util.HashSet;

/**
 * Tests the {@code keySet()} method of {@link TTLCache}.
 * The test verifies that:
 * <ul>
 *   <li>The returned set contains exactly the keys that have been put into the cache.</li>
 *   <li>The returned set is a snapshot – mutating it does not affect the cache.</li>
 * </ul>
 */
public class TTLCache_keySet_10_SBTest {

    @Test
    public void testKeySet() {
        // Create a TTLCache with a very long TTL so entries do not expire during the test.
        // The constructor signature (maxSize, ttlMillis) is used here; adjust if your version differs.
        TTLCache<String, Integer> cache = new TTLCache<String, Integer>(100, 60_000L); // 60 seconds TTL

        // Populate the cache with a few entries.
        cache.put("alpha", 1);
        cache.put("beta", 2);
        cache.put("gamma", 3);

        // Retrieve the key set.
        Set<String> keys = cache.keySet();

        // Expected set of keys.
        Set<String> expected = new HashSet<>();
        expected.add("alpha");
        expected.add("beta");
        expected.add("gamma");

        // Verify the key set matches the expected keys.
        assertEquals("keySet should contain exactly the inserted keys", expected, keys);
        assertEquals("keySet size should be 3", 3, keys.size());

        // Ensure the returned set is a copy – modifying it must not affect the cache.
        keys.remove("alpha");
        assertTrue("Removing from the returned set must not remove the key from the cache",
                cache.keySet().contains("alpha"));
        assertEquals("Cache should still report 3 keys after external modification", 3, cache.keySet().size());
    }
}
