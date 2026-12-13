package com.cedarsoftware.util;

import com.cedarsoftware.util.TTLCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests the {@code putAll(Map<? extends K, ? extends V>)} method of {@link TTLCache}.
 * The test verifies that:
 * <ul>
 *   <li>All entries from the supplied map are added to the cache.</li>
 *   <li>The cache size reflects the number of inserted entries.</li>
 *   <li>Subsequent modifications to the source map do not affect the cache (defensive copy).</li>
 *   <li>Entries respect the TTL configured for the cache and are removed after expiration.</li>
 * </ul>
 */
public class TTLCache_putAll_9_STest {

    @Test
    public void testPutAll() throws Exception {
        // Arrange: create a source map with two entries.
        Map<String, Integer> source = new HashMap<>();
        source.put("alpha", 1);
        source.put("beta", 2);

        // Create a TTLCache with a very short TTL (50 ms) so we can test expiration.
        TTLCache<String, Integer> cache = new TTLCache<>(50L); // TTL expressed in milliseconds

        // Act: put all entries from the source map into the cache.
        cache.putAll(source);

        // Assert: the cache now contains both entries and reports the correct size.
        assertEquals("Cache should contain two entries after putAll", 2, cache.size());
        assertThat(cache.get("alpha"), Matchers.is(1));
        assertThat(cache.get("beta"),  Matchers.is(2));

        // Modify the original map after the putAll call.
        source.put("gamma", 3);

        // The cache must not be affected by later changes to the source map.
        assertNull("Cache must not contain a key that was added to the source map after putAll",
                cache.get("gamma"));
        assertEquals("Cache size must remain unchanged after source map mutation", 2, cache.size());

        // Wait long enough for the entries to expire.
        Thread.sleep(70L); // 70 ms > 50 ms TTL

        // Access the entries to trigger lazy expiration inside the cache.
        assertNull("Expired entry should return null", cache.get("alpha"));
        assertNull("Expired entry should return null", cache.get("beta"));

        // After the lazy expiration the cache should be empty.
        assertTrue("Cache should be empty after TTL expiration", cache.isEmpty());
        assertEquals("Cache size must be zero after expiration", 0, cache.size());
    }
}
