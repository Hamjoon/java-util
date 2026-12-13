package com.cedarsoftware.util;

import com.cedarsoftware.util.TTLCache;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link TTLCache#putAll(Map)}.
 */
public class TTLCache_putAll_9_STest {

    @Test
    public void testPutAll() {
        // Create a TTLCache with a generous TTL so entries do not expire during the test.
        TTLCache<String, Integer> cache = new TTLCache<>(10_000L);

        // Prepare a source map with a couple of entries.
        Map<String, Integer> source = new HashMap<>();
        source.put("alpha", 1);
        source.put("beta", 2);

        // Put all entries into the cache.
        cache.putAll(source);

        // Verify that the cache now contains exactly the entries from the source map.
        assertEquals("Cache size should match source map size after putAll", source.size(), cache.size());
        assertEquals("Value for key 'alpha' should be 1", Integer.valueOf(1), cache.get("alpha"));
        assertEquals("Value for key 'beta' should be 2", Integer.valueOf(2), cache.get("beta"));

        // Mutate the original map after the putAll call and ensure the cache is unaffected.
        source.put("gamma", 3);
        assertNull("Cache should not contain key 'gamma' added after putAll", cache.get("gamma"));
        assertEquals("Cache size should remain unchanged after source map mutation", 2, cache.size());

        // Verify that passing a null map results in a NullPointerException.
        try {
            cache.putAll(null);
            fail("Expected NullPointerException when calling putAll with null");
        } catch (NullPointerException expected) {
            // Expected exception – test passes.
        }
    }
}
