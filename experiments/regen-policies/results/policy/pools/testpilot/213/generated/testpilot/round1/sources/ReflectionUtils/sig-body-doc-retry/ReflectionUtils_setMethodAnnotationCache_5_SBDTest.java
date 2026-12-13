package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;

import java.lang.annotation.Annotation;
import java.lang.reflect.Field;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.Assert.*;

public class ReflectionUtils_setMethodAnnotationCache_5_SBDTest {

    @Test
    public void testSetMethodAnnotationCache() throws Exception {
        // Obtain the private static field that holds the cache (it is an AtomicReference)
        Field cacheField = ReflectionUtils.class.getDeclaredField("METHOD_ANNOTATION_CACHE");
        cacheField.setAccessible(true);

        @SuppressWarnings("unchecked")
        AtomicReference<Map<Object, Annotation>> cacheRef =
                (AtomicReference<Map<Object, Annotation>>) cacheField.get(null);

        // Capture the original cache so we can restore it after the test
        Map<Object, Annotation> originalCache = cacheRef.get();

        try {
            // Create a new, thread‑safe cache implementation
            Map<Object, Annotation> newCache = new ConcurrentHashMap<>();

            // Invoke the method under test
            ReflectionUtils.setMethodAnnotationCache(newCache);

            // Verify that the static field now references the new cache instance
            Map<Object, Annotation> afterCache = cacheRef.get();
            assertSame(
                    "The method annotation cache should be replaced with the provided map",
                    newCache,
                    afterCache
            );
        } finally {
            // Restore the original cache to avoid side effects for other tests
            ReflectionUtils.setMethodAnnotationCache(originalCache);
        }
    }
}
