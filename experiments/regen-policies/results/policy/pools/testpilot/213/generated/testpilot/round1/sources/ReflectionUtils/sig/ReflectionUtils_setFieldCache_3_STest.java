package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.HashMap;
import java.util.Map;
import java.lang.reflect.Field;

/**
 * Tests for {@link ReflectionUtils#setFieldCache(Map)}.
 */
public class ReflectionUtils_setFieldCache_3_STest {

    @Test
    public void testSetFieldCache() throws Exception {
        // Create a fresh cache map and set it via the method under test
        Map<Object, java.lang.reflect.Field> firstCache = new HashMap<>();
        ReflectionUtils.setFieldCache(firstCache);

        // Obtain the private static field that holds the cache inside ReflectionUtils
        Field cacheField = ReflectionUtils.class.getDeclaredField("fieldCache");
        cacheField.setAccessible(true);

        // Verify that the internal cache reference is exactly the map we supplied
        Object internalCache = cacheField.get(null);
        assertSame("ReflectionUtils should store the exact map passed to setFieldCache",
                firstCache, internalCache);

        // Replace the cache with a different map and verify the update
        Map<Object, java.lang.reflect.Field> secondCache = new HashMap<>();
        ReflectionUtils.setFieldCache(secondCache);
        Object updatedCache = cacheField.get(null);
        assertSame("ReflectionUtils should replace the existing cache with the new map",
                secondCache, updatedCache);
    }
}
