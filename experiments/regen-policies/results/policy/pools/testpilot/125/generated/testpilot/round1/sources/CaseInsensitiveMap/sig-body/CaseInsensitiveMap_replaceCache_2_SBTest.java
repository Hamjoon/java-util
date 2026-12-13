package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import com.cedarsoftware.util.LRUCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.lang.reflect.Field;

/**
 * Tests for {@link CaseInsensitiveMap#replaceCache(LRUCache)}.
 */
public class CaseInsensitiveMap_replaceCache_2_SBTest {

    @Test
    public void testReplaceCache() throws Exception {
        // Obtain the private static field that holds the cache.
        Field cacheField = CaseInsensitiveMap.class.getDeclaredField("ciStringCache");
        cacheField.setAccessible(true);

        // Capture the original cache (may be null or an existing instance).
        Object originalCache = cacheField.get(null);

        // Create a mock LRUCache and replace the cache.
        @SuppressWarnings("unchecked")
        LRUCache<String, String> firstMock = Mockito.mock(LRUCache.class);
        CaseInsensitiveMap.replaceCache(firstMock);

        // Verify that the static field now points to the first mock.
        Object afterFirstReplace = cacheField.get(null);
        assertSame("ciStringCache should be set to the first mock instance",
                firstMock, afterFirstReplace);

        // Replace again with a second mock to ensure the method really swaps the reference.
        @SuppressWarnings("unchecked")
        LRUCache<String, String> secondMock = Mockito.mock(LRUCache.class);
        CaseInsensitiveMap.replaceCache(secondMock);

        // Verify that the static field now points to the second mock.
        Object afterSecondReplace = cacheField.get(null);
        assertSame("ciStringCache should be updated to the second mock instance",
                secondMock, afterSecondReplace);

        // Clean‑up: restore the original cache to avoid side‑effects for other tests.
        // (If the original was null we simply set it to null.)
        cacheField.set(null, originalCache);
    }
}
