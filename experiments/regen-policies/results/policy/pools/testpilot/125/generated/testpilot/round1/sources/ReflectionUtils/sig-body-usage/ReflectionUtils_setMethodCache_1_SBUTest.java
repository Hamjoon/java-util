package com.cedarsoftware.util;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class ReflectionUtils_setMethodCache_1_SBUTest {

    @Test
    public void testSetMethodCache() throws Exception {
        // Prepare a custom cache instance
        Map<Object, Method> firstCache = new ConcurrentHashMap<>();
        // Set it via the public API
        ReflectionUtils.setMethodCache(firstCache);

        // Use reflection to read the private static field that backs the cache
        Field cacheField = ReflectionUtils.class.getDeclaredField("METHOD_CACHE");
        cacheField.setAccessible(true);
        Object fieldValue = cacheField.get(null); // static field, so null instance

        // Verify that the field now references the map we supplied
        assertSame("METHOD_CACHE should reference the map passed to setMethodCache", firstCache, fieldValue);

        // Change the cache to a different map and verify the update
        Map<Object, Method> secondCache = new ConcurrentHashMap<>();
        ReflectionUtils.setMethodCache(secondCache);
        Object updatedFieldValue = cacheField.get(null);
        assertSame("METHOD_CACHE should be updated to the new map", secondCache, updatedFieldValue);
        assertNotSame("METHOD_CACHE should no longer reference the first map", firstCache, updatedFieldValue);
    }
}
