package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import com.cedarsoftware.util.LRUCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests the {@code replaceCache} method of {@link CaseInsensitiveMap}.
 */
public class CaseInsensitiveMap_replaceCache_2_SDTest {

    @Test
    public void testReplaceCache() {
        // -----------------------------------------------------------------
        // 1. Verify normal case‑insensitive behaviour before the cache is swapped.
        // -----------------------------------------------------------------
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("Key", 100);
        assertEquals("Map should be case‑insensitive before cache replacement",
                     Integer.valueOf(100), map.get("key"));

        // -----------------------------------------------------------------
        // 2. Replace the internal cache with a mock LRUCache.
        // -----------------------------------------------------------------
        LRUCache mockCache = Mockito.mock(LRUCache.class);
        CaseInsensitiveMap.replaceCache(mockCache);

        // -----------------------------------------------------------------
        // 3. Verify that the map continues to work after the cache swap and
        //    that newly added entries are also case‑insensitive.
        // -----------------------------------------------------------------
        map.put("Another", 200);
        assertEquals("Map should remain case‑insensitive after cache replacement",
                     Integer.valueOf(200), map.get("another"));

        // -----------------------------------------------------------------
        // 4. Verify that passing a null cache does not throw an exception
        //    and does not break the map's behaviour.
        // -----------------------------------------------------------------
        // The current implementation of replaceCache simply ignores a null argument,
        // so we just ensure that no exception is thrown and the map still works.
        CaseInsensitiveMap.replaceCache(null);
        map.put("Third", 300);
        assertEquals("Map should still be case‑insensitive after replaceCache(null)",
                     Integer.valueOf(300), map.get("third"));
    }
}
