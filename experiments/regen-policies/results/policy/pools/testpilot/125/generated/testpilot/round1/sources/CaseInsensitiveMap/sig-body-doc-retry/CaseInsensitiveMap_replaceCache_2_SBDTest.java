package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import com.cedarsoftware.util.LRUCache;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import org.mockito.Mockito;

/**
 * Tests for {@link CaseInsensitiveMap#replaceCache(LRUCache)}.
 */
public class CaseInsensitiveMap_replaceCache_2_SBDTest {

    @Test
    public void testReplaceCache() throws Exception {
        // Access the private static cache field via reflection.
        Field cacheField = CaseInsensitiveMap.class.getDeclaredField("ciStringCache");
        cacheField.setAccessible(true);
        Object originalCache = cacheField.get(null);

        // Create a new mock LRUCache instance.
        LRUCache newCache = Mockito.mock(LRUCache.class);

        // Replace the cache with the mock.
        CaseInsensitiveMap.replaceCache(newCache);

        // Verify that the static field now points to the new cache.
        assertSame("Cache should be replaced with the new instance", newCache, cacheField.get(null));

        // Verify that passing null does NOT change the cache (the method is designed to ignore null).
        CaseInsensitiveMap.replaceCache(null);

        // Ensure the cache is still the mock after the null call.
        assertSame("Cache should remain unchanged after passing null", newCache, cacheField.get(null));

        // Restore the original cache to avoid side‑effects for other tests.
        CaseInsensitiveMap.replaceCache((LRUCache) originalCache);
    }
}
