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

        // Assert: the private static field inside ReflectionUtils now references the same instance
        Field cacheField = ReflectionUtils.class.getDeclaredField("methodCache");
        cacheField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Object, Method> actualCache = (Map<Object, Method>) cacheField.get(null);

        assertSame("ReflectionUtils should store the exact cache instance supplied",
                customCache, actualCache);
    }
}
