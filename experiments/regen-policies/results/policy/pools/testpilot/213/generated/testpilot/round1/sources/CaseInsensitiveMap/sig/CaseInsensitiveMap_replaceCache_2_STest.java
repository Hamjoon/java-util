package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import com.cedarsoftware.util.LRUCache;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import org.mockito.Mockito;

/**
 * Tests the static replaceCache method of {@link CaseInsensitiveMap}.
 */
public class CaseInsensitiveMap_replaceCache_2_STest {

    @Test
    public void testReplaceCache() throws Exception {
        // Arrange: create a mock LRUCache
        @SuppressWarnings("unchecked")
        LRUCache<String, String> mockCache = (LRUCache<String, String>) Mockito.mock(LRUCache.class);

        // Act: replace the internal cache with the mock
        CaseInsensitiveMap.replaceCache(mockCache);

        // Assert: the private static field "cache" now references the mock instance
        Field cacheField = CaseInsensitiveMap.class.getDeclaredField("cache");
        cacheField.setAccessible(true);
        Object actualCache = cacheField.get(null); // static field, so instance is null

        assertSame("The internal cache should be replaced with the provided mock instance",
                mockCache, actualCache);
    }
}
