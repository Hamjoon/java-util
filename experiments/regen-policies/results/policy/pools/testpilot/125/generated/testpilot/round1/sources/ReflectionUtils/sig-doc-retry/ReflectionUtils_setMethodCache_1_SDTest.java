package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Map;

import static org.junit.Assert.assertSame;

/**
 * Test that {@link ReflectionUtils#setMethodCache(Map)} stores the supplied cache
 * in the private static field used by the class.  The field name has changed
 * between library versions (it was {@code methodCache} and later renamed to
 * {@code methodCacheMap}), so the test now looks for either name.
 */
public class ReflectionUtils_setMethodCache_1_SDTest {

    @Test
    public void testSetMethodCache() throws Exception {
        // Arrange: create a mock Map that will act as the custom cache
        @SuppressWarnings("unchecked")
        Map<Object, Method> customCache = Mockito.mock(Map.class);

        // Act: set the custom cache via the public API
        ReflectionUtils.setMethodCache(customCache);

        // Determine the name of the static cache field (methodCache or methodCacheMap)
        Field cacheField;
        try {
            cacheField = ReflectionUtils.class.getDeclaredField("methodCache");
        } catch (NoSuchFieldException e) {
            // Fallback to the name used in newer versions of the library
            cacheField = ReflectionUtils.class.getDeclaredField("methodCacheMap");
        }
        cacheField.setAccessible(true);
        Object actualCache = cacheField.get(null); // static field, so instance is null

        // Assert: the private static field now references the same map we supplied
        assertSame("ReflectionUtils should store the provided cache instance",
                customCache, actualCache);
    }
}
