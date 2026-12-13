package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;

import java.lang.annotation.Annotation;
import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.assertSame;

/**
 * Tests for {@link ReflectionUtils#setMethodAnnotationCache(Map)}.
 */
public class ReflectionUtils_setMethodAnnotationCache_5_SBDTest {

    @Test
    public void testSetMethodAnnotationCache() throws Exception {
        // Obtain the private static field that holds the cache.
        Field cacheField = ReflectionUtils.class.getDeclaredField("METHOD_ANNOTATION_CACHE");
        cacheField.setAccessible(true);

        // Preserve the original cache so we can restore it after the test.
        @SuppressWarnings("unchecked")
        Map<Object, Annotation> originalCache = (Map<Object, Annotation>) cacheField.get(null);

        try {
            // Create a custom cache implementation (a simple HashMap is sufficient for the test).
            Map<Object, Annotation> customCache = new HashMap<>();

            // Invoke the method under test.
            ReflectionUtils.setMethodAnnotationCache(customCache);

            // Verify that the internal static cache reference now points to the custom map.
            @SuppressWarnings("unchecked")
            Map<Object, Annotation> currentCache = (Map<Object, Annotation>) cacheField.get(null);
            assertSame("The method annotation cache should be replaced with the custom map",
                    customCache, currentCache);
        } finally {
            // Restore the original cache to avoid side‑effects for other tests.
            ReflectionUtils.setMethodAnnotationCache(originalCache);
        }
    }
}
