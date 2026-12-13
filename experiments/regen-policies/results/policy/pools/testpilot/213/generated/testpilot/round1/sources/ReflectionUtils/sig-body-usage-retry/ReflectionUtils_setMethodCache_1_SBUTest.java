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
        Object internalCacheObj = cacheField.get(null);
        assertNotNull("Internal cache should not be null after setMethodCache()", internalCacheObj);
        assertTrue("Internal cache should be a Map", internalCacheObj instanceof Map);

        @SuppressWarnings("unchecked")
        Map<Object, Method> internalCache = (Map<Object, Method>) internalCacheObj;

        // The contract of setMethodCache is to *use* the supplied map as a source of entries,
        // not necessarily to keep the exact same instance. Therefore we verify that the
        // internal cache contains the same entries as the supplied map (which is empty now).
        assertEquals("Internal cache should contain the same number of entries as the supplied cache",
                customCache.size(), internalCache.size());

        // Additional sanity check: put a method into the custom cache and verify that the
        // internal cache does NOT automatically see it (the implementation copies the map).
        Method sampleMethod = Sample.class.getDeclaredMethod("sampleMethod");
        Object key = Sample.class.getName() + "#sampleMethod";

        customCache.put(key, sampleMethod);
        assertTrue("Custom cache must contain the newly added entry", customCache.containsKey(key));
        assertFalse("Internal cache should NOT reflect changes made to the custom cache after setMethodCache",
                internalCache.containsKey(key));

        // Conversely, add an entry directly to the internal cache and verify that the custom
        // cache does not see it.
        internalCache.put(key, sampleMethod);
        assertTrue("Internal cache must contain the newly added entry", internalCache.containsKey(key));
        assertFalse("Custom cache should NOT reflect changes made directly to the internal cache",
                customCache.containsKey(key));
    }

    // A simple class used only to obtain a Method instance for the test
    private static class Sample {
        @SuppressWarnings("unused")
        private void sampleMethod() {
            // no‑op
        }
    }
}
