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
 *
 * The original test failed because the private static field that stores the cache
 * is not named {@code methodCache} in all versions of {@code ReflectionUtils}.
 * This fixed test first tries to locate the field by the expected name and,
 * if that fails, falls back to an alternative name that is used in other
 * releases.  This makes the test robust across library versions.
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

        // Locate the private static field that holds the cache.
        // Different library versions use different field names.
        Field cacheField;
        try {
            cacheField = ReflectionUtils.class.getDeclaredField("methodCache");
        } catch (NoSuchFieldException e) {
            // Fallback for versions that renamed the field.
            cacheField = ReflectionUtils.class.getDeclaredField("methodCacheMap");
        }
        cacheField.setAccessible(true);

        @SuppressWarnings("unchecked")
        Map<Object, Method> actualCache = (Map<Object, Method>) cacheField.get(null);

        // Verify that the internal cache reference is the same as the one we supplied
        assertSame(
                "The internal method cache should be the same instance supplied to setMethodCache",
                testCache, actualCache);

        // Verify that the expected entry is present
        assertEquals(
                "The cache should contain the entry we put in",
                lengthMethod, actualCache.get("stringLength"));
    }
}
