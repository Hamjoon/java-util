package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.annotation.Annotation;
import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;
import org.mockito.Mockito;

/**
 * Tests for {@link ReflectionUtils#setMethodAnnotationCache(Map)}.
 */
public class ReflectionUtils_setMethodAnnotationCache_5_SBTest {

    @Test
    public void testSetMethodAnnotationCache() throws Exception {
        // Arrange: create a mock annotation and a map containing it
        Annotation mockAnnotation = Mockito.mock(Annotation.class);
        Map<Object, Annotation> testMap = new HashMap<>();
        testMap.put("testKey", mockAnnotation);

        // Act: set the internal cache via the public static method
        ReflectionUtils.setMethodAnnotationCache(testMap);

        // Assert: retrieve the private static field and verify it now references the same map
        Field cacheField = ReflectionUtils.class.getDeclaredField("METHOD_ANNOTATION_CACHE");
        cacheField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Object, Annotation> cachedMap = (Map<Object, Annotation>) cacheField.get(null);

        // The cache should be the exact same instance we passed in
        assertSame("The METHOD_ANNOTATION_CACHE should be the same instance as the supplied map",
                testMap, cachedMap);

        // The contents of the cache should match what we put in
        assertEquals("Cache should contain the entry we added", mockAnnotation, cachedMap.get("testKey"));
    }
}
