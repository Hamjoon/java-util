package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.lang.reflect.Field;

public class CaseInsensitiveMap_replaceCache_2_SBTest {

    @Test
    public void testReplaceCache() throws Exception {
        // Arrange: create a mock LRUCache
        LRUCache mockCache = Mockito.mock(LRUCache.class);

        // Capture the original value of the static COMMON_STRINGS field so we can restore it later.
        Field commonStringsField = CaseInsensitiveMap.class.getDeclaredField("COMMON_STRINGS");
        commonStringsField.setAccessible(true);
        Object originalValue = commonStringsField.get(null);

        try {
            // Act: replace the cache with our mock.
            CaseInsensitiveMap.replaceCache(mockCache);

            // Assert: the static field should now reference the mock instance.
            Object afterValue = commonStringsField.get(null);
            assertSame(
                "COMMON_STRINGS should be replaced with the provided mock cache",
                mockCache,
                afterValue
            );
        } finally {
            // Cleanup: restore the original value to avoid side‑effects for other tests.
            commonStringsField.set(null, originalValue);
        }
    }
}
