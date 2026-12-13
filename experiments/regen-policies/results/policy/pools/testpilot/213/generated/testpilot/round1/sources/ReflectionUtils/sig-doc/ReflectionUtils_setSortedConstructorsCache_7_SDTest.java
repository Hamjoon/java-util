package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class ReflectionUtils_setSortedConstructorsCache_7_SDTest {

    @Test
    public void testSetSortedConstructorsCache() throws Exception {
        // Arrange: create a mock cache that will be injected
        @SuppressWarnings("unchecked")
        Map<Object, Constructor<?>[]> mockCache = (Map<Object, Constructor<?>[]>) Mockito.mock(Map.class);

        // Use reflection to capture the original cache so we can restore it after the test
        Field cacheField = ReflectionUtils.class.getDeclaredField("sortedConstructorsCache");
        cacheField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Object, Constructor<?>[]> originalCache = (Map<Object, Constructor<?>[]>) cacheField.get(null);

        try {
            // Act: set the custom cache
            ReflectionUtils.setSortedConstructorsCache(mockCache);

            // Assert: the internal static field now references the mock cache
            @SuppressWarnings("unchecked")
            Map<Object, Constructor<?>[]> currentCache = (Map<Object, Constructor<?>[]>) cacheField.get(null);
            assertSame("The sortedConstructorsCache should be replaced by the supplied map", mockCache, currentCache);
        } finally {
            // Cleanup: restore the original cache to avoid side‑effects for other tests
            cacheField.set(null, originalCache);
        }
    }
}
