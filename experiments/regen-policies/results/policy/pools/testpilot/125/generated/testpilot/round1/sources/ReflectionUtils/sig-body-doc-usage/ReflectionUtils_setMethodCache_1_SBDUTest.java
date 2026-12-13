package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import java.lang.reflect.Method;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import static org.junit.Assert.*;

public class ReflectionUtils_setMethodCache_1_SBDUTest {

    // Simple class used for reflection look‑ups
    public static class Sample {
        public void sampleMethod() { /* no‑op */ }
    }

    @Test
    public void testSetMethodCache() throws Exception {
        // 1. Create a custom, thread‑safe cache implementation
        Map<Object, Method> customCache = new ConcurrentHashMap<>();

        // 2. Install the custom cache via the public API
        ReflectionUtils.setMethodCache(customCache);

        // 3. Verify that the internal static cache field now points to our map
        java.lang.reflect.Field cacheField = ReflectionUtils.class.getDeclaredField("METHOD_CACHE");
        cacheField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Object, Method> internalCache = (Map<Object, Method>) cacheField.get(null);
        assertSame("ReflectionUtils should use the supplied cache instance", customCache, internalCache);

        // 4. Perform a reflective lookup that should populate the cache
        Method reflected = ReflectionUtils.getMethod(Sample.class, "sampleMethod");
        assertNotNull("Method should be found via ReflectionUtils", reflected);
        assertEquals("Returned method must match the real method",
                Sample.class.getMethod("sampleMethod"), reflected);

        // 5. Ensure that the custom cache now contains an entry (size > 0)
        assertTrue("Custom cache should have been populated after the lookup",
                customCache.size() > 0);
    }
}
