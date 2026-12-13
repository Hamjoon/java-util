package com.cedarsoftware.util;

import com.cedarsoftware.util.TTLCache;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Map;
import java.util.Collections;
import org.mockito.Mockito;

/**
 * Tests the {@code putAll(Map<? extends K, ? extends V>)} method of {@link TTLCache}.
 * The test verifies that:
 * <ul>
 *   <li>All entries from the supplied map are inserted into the cache.</li>
 *   <li>Existing entries are overwritten by {@code putAll}.</li>
 *   <li>The underlying {@code put} method is invoked exactly once per map entry.</li>
 * </ul>
 */
public class TTLCache_putAll_9_SBTest {

    @Test
    public void testPutAll() {
        // Create a TTLCache with a long TTL so expiration does not interfere with the test.
        TTLCache<String, Integer> realCache = new TTLCache<>(10_000);
        // Spy on the real cache to verify internal calls to put().
        TTLCache<String, Integer> cache = Mockito.spy(realCache);

        // -----------------------------------------------------------------
        // First putAll – two entries
        // -----------------------------------------------------------------
        Map<String, Integer> initialMap = new HashMap<>();
        initialMap.put("alpha", 1);
        initialMap.put("beta", 2);

        cache.putAll(initialMap);

        // Verify that the entries are now present in the cache.
        assertEquals(Integer.valueOf(1), cache.get("alpha"));
        assertEquals(Integer.valueOf(2), cache.get("beta"));

        // Verify that put() was called exactly once for each key/value pair.
        Mockito.verify(cache, Mockito.times(1)).put("alpha", 1);
        Mockito.verify(cache, Mockito.times(1)).put("beta", 2);
        // At this point only the two puts above should have happened.
        Mockito.verify(cache, Mockito.times(2)).put(Mockito.anyString(), Mockito.anyInt());

        // -----------------------------------------------------------------
        // Second putAll – overwrite a single key
        // -----------------------------------------------------------------
        cache.putAll(Collections.singletonMap("alpha", 99));

        // The value for "alpha" should now be updated.
        assertEquals(Integer.valueOf(99), cache.get("alpha"));

        // Verify that put() was invoked once for the overwrite (value 99).
        Mockito.verify(cache, Mockito.times(1)).put("alpha", 99);

        // Now three puts in total have been performed (alpha=1, beta=2, alpha=99).
        Mockito.verify(cache, Mockito.times(3)).put(Mockito.anyString(), Mockito.anyInt());
    }
}
