package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import static org.junit.Assert.*;

public class ReflectionUtils_setConstructorCache_6_SBDUTest {

    @Test
    public void testSetConstructorCache() throws Exception {
        // Arrange: create a custom, thread‑safe cache implementation
        Map<Object, Constructor<?>> customCache = new ConcurrentHashMap<>();

        // Act: set the custom cache via the public API
        ReflectionUtils.setConstructorCache(customCache);

        // Use reflection to obtain the private static field that holds the cache
        Field cacheField = ReflectionUtils.class.getDeclaredField("CONSTRUCTOR_CACHE");
        cacheField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Object, Constructor<?>> internalCache = (Map<Object, Constructor<?>>) cacheField.get(null);

        // Assert: the internal cache reference should be the same instance we supplied
        assertSame("ReflectionUtils should store the exact map instance supplied to setConstructorCache",
                customCache, internalCache);
    }
}
