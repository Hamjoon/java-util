package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Map;

import static org.junit.Assert.assertSame;

public class ReflectionUtils_setMethodCache_1_SDTest {

    @Test
    public void testSetMethodCache() throws Exception {
        // Arrange: create a mock Map that will act as the custom cache
        @SuppressWarnings("unchecked")
        Map<Object, Method> customCache = Mockito.mock(Map.class);

        // Act: set the custom cache via the public API
        ReflectionUtils.setMethodCache(customCache);

        // Assert: the private static field inside ReflectionUtils now references the same map
        Field cacheField = ReflectionUtils.class.getDeclaredField("methodCache");
        cacheField.setAccessible(true);
        Object actualCache = cacheField.get(null); // static field, so instance is null

        assertSame("ReflectionUtils should store the provided cache instance",
                customCache, actualCache);
    }
}
