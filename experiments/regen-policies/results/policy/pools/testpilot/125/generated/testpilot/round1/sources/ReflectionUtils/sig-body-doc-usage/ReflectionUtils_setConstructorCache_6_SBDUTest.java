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
        // Obtain the private static field that holds the constructor cache
        Field cacheField = ReflectionUtils.class.getDeclaredField("CONSTRUCTOR_CACHE");
        cacheField.setAccessible(true);

        // Capture the original cache so we can restore it later (good test hygiene)
        @SuppressWarnings("unchecked")
        Map<Object, Constructor<?>> originalCache = (Map<Object, Constructor<?>>) cacheField.get(null);
        assertNotNull("Original constructor cache should not be null", originalCache);

        // Create a brand‑new, thread‑safe cache implementation
        Map<Object, Constructor<?>> customCache = new ConcurrentHashMap<>();

        // Invoke the method under test
        ReflectionUtils.setConstructorCache(customCache);

        // Verify that the static field now points to our custom cache
        @SuppressWarnings("unchecked")
        Map<Object, Constructor<?>> afterSetCache = (Map<Object, Constructor<?>>) cacheField.get(null);
        assertSame("CONSTRUCTOR_CACHE should be replaced by the custom cache", customCache, afterSetCache);

        // Ensure that the original cache instance is no longer used
        assertNotSame("Original cache instance should not be the same as the new one", originalCache, afterSetCache);

        // Clean up: restore the original cache to avoid side‑effects for other tests
        ReflectionUtils.setConstructorCache(originalCache);
        @SuppressWarnings("unchecked")
        Map<Object, Constructor<?>> restoredCache = (Map<Object, Constructor<?>>) cacheField.get(null);
        assertSame("CONSTRUCTOR_CACHE should be restored to the original instance", originalCache, restoredCache);
    }
}
