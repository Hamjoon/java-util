package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import static org.junit.Assert.assertSame;

public class ReflectionUtils_setConstructorCache_6_SBUTest {

    @Test
    public void testSetConstructorCache() throws Exception {
        // First cache instance
        Map<Object, Constructor<?>> cache1 = new ConcurrentHashMap<>();
        ReflectionUtils.setConstructorCache(cache1);

        // Access the private static field that holds the cache
        Field cacheField = ReflectionUtils.class.getDeclaredField("CONSTRUCTOR_CACHE");
        cacheField.setAccessible(true);
        Object internalCache1 = cacheField.get(null); // static field, instance = null

        // Verify that the internal cache reference is exactly the one we supplied
        assertSame("CONSTRUCTOR_CACHE should reference the first supplied map", cache1, internalCache1);

        // Second cache instance – replace the first one
        Map<Object, Constructor<?>> cache2 = new ConcurrentHashMap<>();
        ReflectionUtils.setConstructorCache(cache2);

        Object internalCache2 = cacheField.get(null);
        assertSame("CONSTRUCTOR_CACHE should be replaced by the second supplied map", cache2, internalCache2);
        // Ensure the first map is no longer referenced
        assertSame("The cache should have been replaced, not duplicated", cache2, internalCache2);
    }
}
