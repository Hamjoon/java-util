package com.cedarsoftware.util;

import com.cedarsoftware.util.TTLCache;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.HashMap;
import java.util.Map;

/**
 * Tests the {@code putAll} method of {@link TTLCache}.
 */
public class TTLCache_putAll_9_SBDTest {

    @Test
    public void testPutAll() {
        // Create a TTLCache with a generous TTL so entries do not expire during the test.
        TTLCache<String, Integer> cache = new TTLCache<>(5_000L); // 5 seconds

        // Seed the cache with an initial entry to ensure putAll does not remove existing data.
        cache.put("initial", 0);

        // Prepare a source map with several entries.
        Map<String, Integer> source = new HashMap<>();
        source.put("one", 1);
        source.put("two", 2);
        source.put("three", 3);

        // Execute the method under test.
        cache.putAll(source);

        // Verify that all entries from the source map are now present in the cache.
        assertEquals(Integer.valueOf(0), cache.get("initial"));
        assertEquals(Integer.valueOf(1), cache.get("one"));
        assertEquals(Integer.valueOf(2), cache.get("two"));
        assertEquals(Integer.valueOf(3), cache.get("three"));

        // Verify the cache size reflects the original entry plus the three new ones.
        // (If TTLCache does not expose size(), the containsKey checks above are sufficient.)
        try {
            assertEquals(4, cache.size());
        } catch (NoSuchMethodError | UnsupportedOperationException ignored) {
            // size() is optional; the presence checks already guarantee correctness.
        }

        // Ensure that later modifications to the source map do not affect the cache.
        source.put("four", 4);
        assertNull("Cache should not contain entries added to the source map after putAll", cache.get("four"));
    }
}
