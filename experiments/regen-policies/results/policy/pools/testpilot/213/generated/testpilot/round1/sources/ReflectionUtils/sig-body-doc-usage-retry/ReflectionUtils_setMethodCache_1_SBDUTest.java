package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.Assert.*;

public class ReflectionUtils_setMethodCache_1_SBDUTest {

    @Test
    public void testSetMethodCache() throws Exception {
        // Arrange: create a custom, thread‑safe cache
        Map<Object, Method> customCache = new ConcurrentHashMap<>();

        // Act: inject the custom cache into ReflectionUtils
        ReflectionUtils.setMethodCache(customCache);

        // Assert: the private static field METHOD_CACHE now references our custom map
        Field cacheField = ReflectionUtils.class.getDeclaredField("METHOD_CACHE");
        cacheField.setAccessible(true);

        // The field is an AtomicReference holding the actual map
        @SuppressWarnings("unchecked")
        AtomicReference<Map<Object, Method>> cacheRef =
                (AtomicReference<Map<Object, Method>>) cacheField.get(null);

        Map<Object, Method> actualCache = cacheRef.get();

        assertSame("ReflectionUtils should use the supplied cache instance", customCache, actualCache);
    }
}
