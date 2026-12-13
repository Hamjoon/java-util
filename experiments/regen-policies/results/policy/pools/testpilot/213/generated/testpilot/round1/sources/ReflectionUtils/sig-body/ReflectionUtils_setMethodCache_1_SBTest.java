package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;
import static org.junit.Assert.*;

public class ReflectionUtils_setMethodCache_1_SBTest {

    @Test
    public void testSetMethodCache() throws Exception {
        // Obtain the private static METHOD_CACHE field from ReflectionUtils
        Field cacheField = ReflectionUtils.class.getDeclaredField("METHOD_CACHE");
        cacheField.setAccessible(true);

        // Preserve the original cache so we can restore it after the test
        @SuppressWarnings("unchecked")
        Map<Object, Method> originalCache = (Map<Object, Method>) cacheField.get(null);

        try {
            // Prepare a test map with a known entry
            Map<Object, Method> testMap = new HashMap<>();
            String testKey = "testKey";
            Method testMethod = ReflectionUtils.class.getMethod("setMethodCache", Map.class);
            testMap.put(testKey, testMethod);

            // Invoke the method under test
            ReflectionUtils.setMethodCache(testMap);

            // Retrieve the cache that ReflectionUtils is now using
            @SuppressWarnings("unchecked")
            Map<Object, Method> currentCache = (Map<Object, Method>) cacheField.get(null);

            // Verify that the cache contains the entry we supplied
            assertNotNull("Cache should not be null after setMethodCache", currentCache);
            assertTrue("Cache should contain the test key", currentCache.containsKey(testKey));
            assertEquals("Cache should map the test key to the correct Method",
                    testMethod, currentCache.get(testKey));
        } finally {
            // Restore the original cache to avoid side‑effects for other tests
            // We set the field directly to bypass any additional wrapping logic
            cacheField.set(null, originalCache);
        }
    }
}
