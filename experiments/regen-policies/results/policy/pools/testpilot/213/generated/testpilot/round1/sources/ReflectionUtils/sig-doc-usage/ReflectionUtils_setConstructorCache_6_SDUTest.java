package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.util.concurrent.ConcurrentHashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class ReflectionUtils_setConstructorCache_6_SDUTest {

    @Test
    public void testSetConstructorCache() throws Exception {
        // Preserve the original cache so we can restore it after the test
        Field cacheField = ReflectionUtils.class.getDeclaredField("constructorCache");
        cacheField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Object, Constructor<?>> originalCache = (Map<Object, Constructor<?>>) cacheField.get(null);

        // Create a new custom cache implementation
        Map<Object, Constructor<?>> customCache = new ConcurrentHashMap<>();

        // Put a known entry into the custom cache to later verify it is the same instance
        Constructor<?> stringCtor = String.class.getDeclaredConstructor();
        customCache.put(String.class, stringCtor);

        // Switch the internal cache to the custom one
        ReflectionUtils.setConstructorCache(customCache);

        // Verify that the internal static field now points to our custom cache
        @SuppressWarnings("unchecked")
        Map<Object, Constructor<?>> afterSetCache = (Map<Object, Constructor<?>>) cacheField.get(null);
        assertSame("ReflectionUtils should use the cache instance supplied via setConstructorCache",
                customCache, afterSetCache);

        // Verify that the entry we placed in the custom cache is visible through the internal cache
        assertEquals("The constructor stored in the custom cache must be retrievable via the internal cache",
                stringCtor, afterSetCache.get(String.class));

        // Clean‑up: restore the original cache to avoid side‑effects for other tests
        ReflectionUtils.setConstructorCache(originalCache);
    }
}
