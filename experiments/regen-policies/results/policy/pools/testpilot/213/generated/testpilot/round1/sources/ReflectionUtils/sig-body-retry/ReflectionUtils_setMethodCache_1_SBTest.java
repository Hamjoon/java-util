package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;

import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.Assert.*;

public class ReflectionUtils_setMethodCache_1_SBTest {

    @Test
    public void testSetMethodCache() throws Exception {
        // Obtain the private static METHOD_CACHE field from ReflectionUtils
        // The field is an AtomicReference<Map<Object,Method>>
        java.lang.reflect.Field cacheField = ReflectionUtils.class.getDeclaredField("METHOD_CACHE");
        cacheField.setAccessible(true);

        // Preserve the original cache so we can restore it after the test
        @SuppressWarnings("unchecked")
        AtomicReference<Map<Object, Method>> cacheRef =
                (AtomicReference<Map<Object, Method>>) cacheField.get(null);
        Map<Object, Method> originalCache = cacheRef.get();

        try {
            // Prepare a test map with a known entry
            Map<Object, Method> testMap = new HashMap<>();
            String testKey = "testKey";
            Method testMethod = ReflectionUtils.class.getMethod("setMethodCache", Map.class);
            testMap.put(testKey, testMethod);

            // Invoke the method under test – it should replace the AtomicReference's value
            ReflectionUtils.setMethodCache(testMap);

            // Retrieve the cache that ReflectionUtils is now using
            Map<Object, Method> currentCache = cacheRef.get();

            // Verify that the cache contains the entry we supplied
            assertNotNull("Cache should not be null after setMethodCache", currentCache);
            assertTrue("Cache should contain the test key", currentCache.containsKey(testKey));
            assertEquals("Cache should map the test key to the correct Method",
                    testMethod, currentCache.get(testKey));
        } finally {
            // Restore the original cache to avoid side‑effects for other tests
            cacheRef.set(originalCache);
        }
    }
}
