package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;
import java.lang.reflect.Field;
import java.util.Map;
import java.util.HashMap;

/**
 * Tests for {@link ReflectionUtils#setMethodCache(java.util.Map)}.
 */
public class ReflectionUtils_setMethodCache_1_STest {

    @Test
    public void testSetMethodCache() throws Exception {
        // Prepare a map with a known entry
        Map<Object, Method> testCache = new HashMap<>();
        Method lengthMethod = String.class.getMethod("length");
        testCache.put("stringLength", lengthMethod);

        // Invoke the method under test
        ReflectionUtils.setMethodCache(testCache);

        // Use reflection to read the private static field that holds the cache
        Field cacheField = ReflectionUtils.class.getDeclaredField("methodCache");
        cacheField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Object, Method> actualCache = (Map<Object, Method>) cacheField.get(null);

        // Verify that the internal cache reference is the same as the one we supplied
        assertSame("The internal method cache should be the same instance supplied to setMethodCache",
                testCache, actualCache);

        // Verify that the expected entry is present
        assertEquals("The cache should contain the entry we put in",
                lengthMethod, actualCache.get("stringLength"));
    }
}
