package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import static org.junit.Assert.*;

public class ReflectionUtils_setMethodCache_1_SBUTest {

    @Test
    public void testSetMethodCache() throws Exception {
        // Arrange: create a thread‑safe map that will be used as the method cache
        ConcurrentHashMap<Object, Method> customCache = new ConcurrentHashMap<>();

        // Act: install the custom cache via the public API
        ReflectionUtils.setMethodCache(customCache);

        // Use reflection to obtain the private static field that holds the cache inside ReflectionUtils
        Field cacheField = ReflectionUtils.class.getDeclaredField("METHOD_CACHE");
        cacheField.setAccessible(true);
        Object internalCache = cacheField.get(null);

        // Assert: the internal cache should be the exact instance we supplied
        assertSame("ReflectionUtils should use the supplied cache instance", customCache, internalCache);

        // Additional sanity check: put a method into the custom cache and verify it is visible through the internal cache
        Method sampleMethod = Sample.class.getDeclaredMethod("sampleMethod");
        Object key = Sample.class.getName() + "#sampleMethod"; // the key format is not documented; we just reuse the same key
        customCache.put(key, sampleMethod);

        @SuppressWarnings("unchecked")
        Map<Object, Method> retrievedCache = (Map<Object, Method>) internalCache;
        assertTrue("The method placed in the custom cache must be retrievable via the internal cache",
                retrievedCache.containsKey(key) && retrievedCache.get(key) == sampleMethod);
    }

    // A simple class used only to obtain a Method instance for the test
    private static class Sample {
        @SuppressWarnings("unused")
        private void sampleMethod() {
            // no‑op
        }
    }
}
