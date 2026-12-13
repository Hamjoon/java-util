package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import static org.junit.Assert.*;

public class ReflectionUtils_setMethodCache_1_SDUTest {

    @Test
    public void testSetMethodCache() throws Exception {
        // Arrange: create a custom cache instance
        Map<Object, Method> customCache = new ConcurrentHashMap<>();

        // Act: set the custom cache via the public API
        ReflectionUtils.setMethodCache(customCache);

        // Assert: locate the (private) static cache field inside ReflectionUtils
        Field cacheField = null;
        for (Field f : ReflectionUtils.class.getDeclaredFields()) {
            // The cache is a static Map; we accept any Map field.
            if (Map.class.isAssignableFrom(f.getType()) && java.lang.reflect.Modifier.isStatic(f.getModifiers())) {
                cacheField = f;
                break;
            }
        }
        assertNotNull("Unable to locate the method cache field in ReflectionUtils", cacheField);
        cacheField.setAccessible(true);

        @SuppressWarnings("unchecked")
        Map<Object, Method> actualCache = (Map<Object, Method>) cacheField.get(null);

        // Verify that the exact instance we supplied is now stored inside ReflectionUtils
        assertSame("ReflectionUtils should store the exact cache instance supplied",
                customCache, actualCache);
    }
}
