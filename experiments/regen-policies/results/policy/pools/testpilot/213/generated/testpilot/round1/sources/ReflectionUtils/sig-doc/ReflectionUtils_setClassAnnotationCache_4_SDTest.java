package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.annotation.Annotation;
import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class ReflectionUtils_setClassAnnotationCache_4_SDTest {

    @Test
    public void testSetClassAnnotationCache() throws Exception {
        // Create a mock Map that will act as the custom cache
        @SuppressWarnings("unchecked")
        Map<Object, Annotation> mockCache = Mockito.mock(Map.class);

        // Use reflection to locate the private static cache field inside ReflectionUtils
        Field cacheField = null;
        for (Field f : ReflectionUtils.class.getDeclaredFields()) {
            if (Map.class.isAssignableFrom(f.getType())) {
                // Heuristic: the first Map field is the class‑annotation cache
                cacheField = f;
                break;
            }
        }
        assertNotNull("Unable to locate the class‑annotation cache field in ReflectionUtils", cacheField);
        cacheField.setAccessible(true);

        // Capture the original cache instance (should not be the mock)
        Object originalCache = cacheField.get(null);
        assertNotSame("Original cache should not be the mock before setting", mockCache, originalCache);

        // Invoke the method under test
        ReflectionUtils.setClassAnnotationCache(mockCache);

        // Verify that the static field now references the mock cache
        Object updatedCache = cacheField.get(null);
        assertSame("Cache field should be replaced with the mock after setClassAnnotationCache", mockCache, updatedCache);
    }
}
