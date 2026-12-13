package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;

import java.lang.reflect.Method;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import static org.junit.Assert.*;

public class ReflectionUtils_setMethodCache_1_SUTest {

    @Test
    public void testSetMethodCache() throws Exception {
        // Arrange: create a custom cache instance
        Map<Object, Method> customCache = new ConcurrentHashMap<>();

        // Act: replace the internal method cache with our custom one
        ReflectionUtils.setMethodCache(customCache);

        // Assert 1: the private static field inside ReflectionUtils now points to our map
        java.lang.reflect.Field cacheField = ReflectionUtils.class.getDeclaredField("methodCache");
        cacheField.setAccessible(true);
        Object fieldValue = cacheField.get(null);
        assertSame("ReflectionUtils should use the supplied method cache", customCache, fieldValue);

        // Assert 2: a subsequent reflective lookup stores the Method in our custom cache
        Method substringMethod = ReflectionUtils.getMethod(String.class, "substring", int.class, int.class);
        assertNotNull("Method lookup should succeed", substringMethod);
        assertTrue("Custom cache should contain the looked‑up method", customCache.containsValue(substringMethod));
    }
}
