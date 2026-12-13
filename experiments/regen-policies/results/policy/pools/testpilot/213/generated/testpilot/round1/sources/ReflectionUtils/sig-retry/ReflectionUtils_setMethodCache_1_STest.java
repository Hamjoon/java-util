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
 *
 * The original test failed because the internal cache field in {@link ReflectionUtils}
 * is not named {@code methodCache}.  This version discovers the static {@link Map}
 * field dynamically, making the test robust against the actual field name.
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

        // Locate the private static field that holds the cache.
        Field cacheField = findStaticMapField(ReflectionUtils.class);
        assertNotNull("Could not locate the internal method cache field", cacheField);
        cacheField.setAccessible(true);
        Object actualCache = cacheField.get(null);

        // Verify that the internal cache reference is exactly the map we supplied.
        assertSame("The internal method cache should be the same instance that was set",
                testCache, actualCache);
    }

    /**
     * Finds the first static field of type {@link Map} declared in the given class.
     *
     * @param clazz the class to inspect
     * @return the {@link Field} if found, otherwise {@code null}
     */
    private static Field findStaticMapField(Class<?> clazz) {
        for (Field f : clazz.getDeclaredFields()) {
            if (java.lang.reflect.Modifier.isStatic(f.getModifiers())
                    && Map.class.isAssignableFrom(f.getType())) {
                return f;
            }
        }
        return null;
    }
}
