package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;

import java.lang.reflect.Constructor;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

import static org.junit.Assert.*;

public class ReflectionUtils_setConstructorCache_6_SBTest {

    @Test
    public void testSetConstructorCache() throws Exception {
        // Prepare a simple map with a known entry
        Map<Object, Constructor<?>> customMap = new ConcurrentHashMap<>();
        Constructor<String> stringCtor = String.class.getDeclaredConstructor();
        customMap.put("myKey", stringCtor);

        // Invoke the method under test
        ReflectionUtils.setConstructorCache(customMap);

        // Use reflection to obtain the private static CONSTRUCTOR_CACHE field
        java.lang.reflect.Field cacheField = ReflectionUtils.class.getDeclaredField("CONSTRUCTOR_CACHE");
        cacheField.setAccessible(true);
        Object internalCache = cacheField.get(null);

        // The internal cache should be a thread‑safe map (ConcurrentMap) and contain our entry
        assertTrue("CONSTRUCTOR_CACHE should be a ConcurrentMap",
                internalCache instanceof ConcurrentMap);
        @SuppressWarnings("unchecked")
        Map<Object, Constructor<?>> cacheMap = (Map<Object, Constructor<?>>) internalCache;
        assertEquals("Cache should contain the entry we supplied", stringCtor, cacheMap.get("myKey"));
    }
}
