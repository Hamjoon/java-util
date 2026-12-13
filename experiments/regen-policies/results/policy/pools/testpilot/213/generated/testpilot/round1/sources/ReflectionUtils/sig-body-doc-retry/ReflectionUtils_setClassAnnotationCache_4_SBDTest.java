package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.annotation.Annotation;
import java.lang.reflect.Field;
import java.util.Map;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.Assert.assertSame;

/**
 * Tests for {@link ReflectionUtils#setClassAnnotationCache(Map)}.
 */
public class ReflectionUtils_setClassAnnotationCache_4_SBDTest {

    @Test
    public void testSetClassAnnotationCache() throws Exception {
        // Obtain the private static field that holds the cache (an AtomicReference).
        Field cacheField = ReflectionUtils.class.getDeclaredField("CLASS_ANNOTATION_CACHE");
        cacheField.setAccessible(true);

        @SuppressWarnings("unchecked")
        AtomicReference<Map<Object, Annotation>> cacheRef =
                (AtomicReference<Map<Object, Annotation>>) cacheField.get(null);

        // Preserve the original cache so we can restore it after the test.
        @SuppressWarnings("unchecked")
        Map<Object, Annotation> originalCache = cacheRef.get();

        // Create a mock cache implementation.
        @SuppressWarnings("unchecked")
        Map<Object, Annotation> mockCache = Mockito.mock(Map.class);

        try {
            // Set the mock cache via the public API.
            ReflectionUtils.setClassAnnotationCache(mockCache);

            // Verify that the internal static field now points to the mock cache.
            @SuppressWarnings("unchecked")
            Map<Object, Annotation> currentCache = cacheRef.get();
            assertSame(
                    "The class annotation cache should be replaced with the provided map",
                    mockCache,
                    currentCache
            );
        } finally {
            // Restore the original cache to avoid side‑effects for other tests.
            ReflectionUtils.setClassAnnotationCache(originalCache);
        }
    }
}
