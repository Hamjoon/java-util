package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import com.cedarsoftware.util.LRUCache;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link CaseInsensitiveMap#replaceCache(LRUCache)}.
 */
public class CaseInsensitiveMap_replaceCache_2_STest {

    @Test
    public void testReplaceCache() {
        // -----------------------------------------------------------------
        // 1. Create a mock LRUCache that will be injected into the map.
        // -----------------------------------------------------------------
        @SuppressWarnings("unchecked")
        LRUCache<String, String> mockCache = (LRUCache<String, String>) Mockito.mock(LRUCache.class);
        // The map asks the cache for a lower‑cased version of the key.
        // Return null so the map will store a new entry in the cache.
        Mockito.when(mockCache.get(Mockito.anyString())).thenReturn(null);

        // -----------------------------------------------------------------
        // 2. Replace the static cache used by CaseInsensitiveMap.
        // -----------------------------------------------------------------
        CaseInsensitiveMap.replaceCache(mockCache);

        // -----------------------------------------------------------------
        // 3. Create a fresh map and perform an operation that must hit the cache.
        // -----------------------------------------------------------------
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
        map.put("TeStKeY", "value1");

        // The map should have queried the cache with the original key.
        Mockito.verify(mockCache).get("TeStKeY");
        // And because the cache returned null, it should have stored the lower‑cased key.
        Mockito.verify(mockCache).put("testkey", "TeStKeY");

        // -----------------------------------------------------------------
        // 4. Verify that subsequent look‑ups use the (now populated) cache.
        // -----------------------------------------------------------------
        // Reset interactions so we can verify the next call cleanly.
        Mockito.reset(mockCache);
        // Simulate a cache hit: the cache already knows that "testkey" maps to "TeStKeY".
        Mockito.when(mockCache.get("testkey")).thenReturn("TeStKeY");

        // Retrieve the value using a different case – this forces the map to use the cache.
        String retrieved = map.get("TESTKEY");
        assertEquals("value1", retrieved);

        // The map should have asked the cache for the lower‑cased form.
        Mockito.verify(mockCache).get("testkey");
        // No additional put should have been performed because the entry was cached.
        Mockito.verify(mockCache, Mockito.never()).put(Mockito.anyString(), Mockito.anyString());
    }
}
