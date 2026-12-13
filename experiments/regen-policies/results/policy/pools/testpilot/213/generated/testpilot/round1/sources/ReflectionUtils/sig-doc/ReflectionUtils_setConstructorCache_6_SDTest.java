package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class ReflectionUtils_setConstructorCache_6_SDTest {

    @Test
    public void testSetConstructorCache() throws Exception {
        // Arrange: create a custom cache implementation
        Map<Object, Constructor<?>> customCache = new HashMap<>();

        // Act: set the custom cache on ReflectionUtils
        ReflectionUtils.setConstructorCache(customCache);

        // Assert: the private static field that holds the cache now references our custom cache
        Field cacheField = ReflectionUtils.class.getDeclaredField("constructorCache");
        cacheField.setAccessible(true);
        Object actualCache = cacheField.get(null);
        assertSame("ReflectionUtils should use the cache instance supplied via setConstructorCache",
                customCache, actualCache);
    }
}
