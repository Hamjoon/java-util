package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;

import java.lang.reflect.Constructor;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class ReflectionUtils_setConstructorCache_6_SBDTest {

    @Test
    public void testSetConstructorCache() throws Exception {
        // Arrange – create a custom cache and put a known entry in it
        Map<Object, Constructor<?>> customCache = new HashMap<>();
        Constructor<String> stringCtor = String.class.getDeclaredConstructor();
        customCache.put("testKey", stringCtor);

        // Act – set the custom cache on ReflectionUtils
        ReflectionUtils.setConstructorCache(customCache);

        // Assert – the private static CONSTRUCTOR_CACHE field now references our map
        java.lang.reflect.Field cacheField = ReflectionUtils.class.getDeclaredField("CONSTRUCTOR_CACHE");
        cacheField.setAccessible(true);
        Object fieldValue = cacheField.get(null);

        // The field should hold the exact map we supplied (no wrapping in this implementation)
        assertSame("The constructor cache should be the custom map we supplied", customCache, fieldValue);

        // Verify that the entry we placed in the map is still present via the field reference
        @SuppressWarnings("unchecked")
        Map<Object, Constructor<?>> cacheFromField = (Map<Object, Constructor<?>>) fieldValue;
        assertEquals("The entry stored in the custom cache must be retrievable", stringCtor, cacheFromField.get("testKey"));
    }
}
