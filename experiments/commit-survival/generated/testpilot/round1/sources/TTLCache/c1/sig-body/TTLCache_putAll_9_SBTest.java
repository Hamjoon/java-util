package com.cedarsoftware.util;

import com.cedarsoftware.util.TTLCache;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests the {@code putAll(Map<? extends K, ? extends V>)} implementation of {@link TTLCache}.
 * The test verifies that:
 * <ul>
 *   <li>All entries from the supplied map are present in the cache immediately after {@code putAll}.</li>
 *   <li>The cache size matches the size of the source map.</li>
 *   <li>Entries expire after the configured TTL.</li>
 * </ul>
 */
public class TTLCache_putAll_9_SBTest {

    @Test
    public void testPutAll() {
        // Create a cache with a short TTL (200 ms) so the test runs quickly.
        TTLCache<String, Integer> cache = new TTLCache<>(200L);

        // Prepare a source map with several entries.
        Map<String, Integer> source = new HashMap<>();
        source.put("one",   1);
        source.put("two",   2);
        source.put("three", 3);

        // Exercise the method under test.
        cache.putAll(source);

        // ---- Immediate verification -------------------------------------------------
        // The cache should now contain exactly the same entries as the source map.
        assertEquals("Cache size should match source map size", source.size(), cache.size());
        for (Map.Entry<String, Integer> e : source.entrySet()) {
            assertEquals("Value for key '" + e.getKey() + "' should be stored",
                         e.getValue(), cache.get(e.getKey()));
        }

        // ---- Expiration verification -------------------------------------------------
        // Wait long enough for the TTL to elapse, then ensure the entries have been removed.
        try {
            Thread.sleep(300L); // 300 ms > 200 ms TTL
        } catch (InterruptedException ignored) {
            Thread.currentThread().interrupt();
        }

        for (String key : source.keySet()) {
            assertNull("Entry for key '" + key + "' should have expired", cache.get(key));
        }
    }
}
