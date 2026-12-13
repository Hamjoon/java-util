package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.annotation.Annotation;
import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class ReflectionUtils_setMethodAnnotationCache_5_STest {

    @Test
    public void testSetMethodAnnotationCache() throws Exception {
        // Obtain the private static field that holds the cache
        Field cacheField = ReflectionUtils.class.getDeclaredField("methodAnnotationCache");
        cacheField.setAccessible(true);

        // Preserve the original cache so we can restore it after the test
        @SuppressWarnings("unchecked")
        Map<Object, Annotation> originalCache = (Map<Object, Annotation>) cacheField.get(null);

        try {
            // Create a mock Annotation and a map containing it
            Annotation mockAnnotation = Mockito.mock(Annotation.class);
            Map<Object, Annotation> testCache = new HashMap<>();
            testCache.put("testKey", mockAnnotation);

            // Invoke the method under test
            ReflectionUtils.setMethodAnnotationCache(testCache);

            // Verify that the internal cache now references the map we supplied
            @SuppressWarnings("unchecked")
            Map<Object, Annotation> internalCache = (Map<Object, Annotation>) cacheField.get(null);
            assertSame("The internal cache should be the same instance supplied to setMethodAnnotationCache",
                    testCache, internalCache);

            // Verify that the content of the cache is as expected
            assertTrue("Cache should contain the test key", internalCache.containsKey("testKey"));
            assertEquals("Cache should return the mock annotation for the test key",
                    mockAnnotation, internalCache.get("testKey"));

            // Mutate the supplied map and ensure the internal cache reflects the change (same reference)
            Annotation anotherMock = Mockito.mock(Annotation.class);
            testCache.put("secondKey", anotherMock);
            assertTrue("After mutation, internal cache should contain the new entry",
                    internalCache.containsKey("secondKey"));
            assertEquals("The new entry should be the second mock annotation",
                    anotherMock, internalCache.get("secondKey"));
        } finally {
            // Restore the original cache to avoid side‑effects for other tests
            ReflectionUtils.setMethodAnnotationCache(originalCache);
        }
    }
}
