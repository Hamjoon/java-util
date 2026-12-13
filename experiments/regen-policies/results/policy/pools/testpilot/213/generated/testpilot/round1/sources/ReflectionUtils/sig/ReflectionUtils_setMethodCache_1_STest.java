package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link ReflectionUtils#setMethodCache(Map)}.
 */
public class ReflectionUtils_setMethodCache_1_STest {

    @Test
    public void testSetMethodCache() throws Exception {
        // Prepare a test cache with a single entry.
        Map<Object, Method> testCache = new HashMap<>();
        Method lengthMethod = String.class.getMethod("length");
        testCache.put("stringLength", lengthMethod);

        // Invoke the method under test.
        ReflectionUtils.setMethodCache(testCache);

        // Use reflection to read the private static field that holds the cache.
        Field cacheField = ReflectionUtils.class.getDeclaredField("methodCache");
        cacheField.setAccessible(true);
        Object actualCache = cacheField.get(null);

        // Verify that the internal cache reference is exactly the map we supplied.
        assertSame("The internal method cache should be the same instance that was set",
                testCache, actualCache);
    }
}
