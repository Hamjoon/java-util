package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.lang.annotation.Annotation;
import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link ReflectionUtils#setClassAnnotationCache(Map)}.
 */
public class ReflectionUtils_setClassAnnotationCache_4_STest {

    @Test
    public void testSetClassAnnotationCache() throws Exception {
        // Prepare a dummy cache map with a mock annotation entry
        Map<Object, Annotation> dummyCache = new HashMap<>();
        Annotation mockAnnotation = Mockito.mock(Annotation.class);
        dummyCache.put("dummyKey", mockAnnotation);

        // Invoke the method under test
        ReflectionUtils.setClassAnnotationCache(dummyCache);

        // Use reflection to obtain the private static field that holds the cache
        Field cacheField = ReflectionUtils.class.getDeclaredField("classAnnotationCache");
        cacheField.setAccessible(true);
        Object fieldValue = cacheField.get(null); // static field, so instance is null

        // Verify that the internal cache reference is exactly the map we supplied
        assertSame("The internal cache should be the same instance that was passed in", dummyCache, fieldValue);

        // Now test that passing null clears the cache (if the implementation allows it)
        ReflectionUtils.setClassAnnotationCache(null);
        Object clearedValue = cacheField.get(null);
        assertNull("The internal cache should be null after setting a null map", clearedValue);
    }
}
