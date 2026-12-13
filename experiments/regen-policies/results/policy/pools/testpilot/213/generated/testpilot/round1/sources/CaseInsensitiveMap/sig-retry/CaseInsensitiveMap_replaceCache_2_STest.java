package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import com.cedarsoftware.util.LRUCache;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import org.mockito.Mockito;

/**
 * Tests the static replaceCache method of {@link CaseInsensitiveMap}.
 *
 * The original test failed because the internal cache field is not named
 * {@code "cache"} (or it may be declared with a different modifier).  This
 * version discovers the field dynamically by looking for a field whose type
 * is {@link LRUCache}, making the test robust against name changes.
 */
public class CaseInsensitiveMap_replaceCache_2_STest {

    @Test
    public void testReplaceCache() throws Exception {
        // Arrange: create a mock LRUCache
        @SuppressWarnings("unchecked")
        LRUCache<String, String> mockCache = (LRUCache<String, String>) Mockito.mock(LRUCache.class);

        // Act: replace the internal cache with the mock
        CaseInsensitiveMap.replaceCache(mockCache);

        // Assert: locate the LRUCache field inside CaseInsensitiveMap
        Field cacheField = null;
        for (Field f : CaseInsensitiveMap.class.getDeclaredFields()) {
            if (LRUCache.class.isAssignableFrom(f.getType())) {
                cacheField = f;
                break;
            }
        }
        assertNotNull("Unable to locate the LRUCache field inside CaseInsensitiveMap", cacheField);
        cacheField.setAccessible(true);

        // The field is expected to be static; pass null as the instance argument.
        Object actualCache = cacheField.get(null);

        assertSame(
                "The internal cache should be replaced with the provided mock instance",
                mockCache,
                actualCache
        );
    }
}
