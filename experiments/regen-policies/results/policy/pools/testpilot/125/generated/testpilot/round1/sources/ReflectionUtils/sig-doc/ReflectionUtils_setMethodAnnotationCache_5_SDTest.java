package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.annotation.Annotation;
import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.assertSame;

/**
 * Tests for {@link ReflectionUtils#setMethodAnnotationCache(Map)}.
 */
public class ReflectionUtils_setMethodAnnotationCache_5_SDTest {

    @Test
    public void testSetMethodAnnotationCache() throws Exception {
        // Arrange: create a mock cache implementation
        @SuppressWarnings("unchecked")
        Map<Object, Annotation> mockCache = Mockito.mock(Map.class);

        // Act: set the custom cache via the public API
        ReflectionUtils.setMethodAnnotationCache(mockCache);

        // Assert: the private static field inside ReflectionUtils now references the mock cache
        Field cacheField = ReflectionUtils.class.getDeclaredField("methodAnnotationCache");
        cacheField.setAccessible(true);
        Object actualCache = cacheField.get(null); // static field, so instance is null

        assertSame("ReflectionUtils should store the provided cache instance",
                mockCache, actualCache);
    }
}
