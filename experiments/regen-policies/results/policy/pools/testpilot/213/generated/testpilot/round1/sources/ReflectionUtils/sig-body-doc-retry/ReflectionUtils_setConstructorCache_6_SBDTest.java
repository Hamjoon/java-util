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

        // Assert – the private static CONSTRUCTOR_CACHE field now references a map containing our entry
        java.lang.reflect.Field cacheField = ReflectionUtils.class.getDeclaredField("CONSTRUCTOR_CACHE");
        cacheField.setAccessible(true);
        Object fieldValue = cacheField.get(null);

        // The field should contain a map with the same contents as the one we supplied.
        assertTrue("The constructor cache field should be a Map", fieldValue instanceof Map);
        @SuppressWarnings("unchecked")
        Map<Object, Constructor<?>> cacheFromField = (Map<Object, Constructor<?>>) fieldValue;

        // Compare the maps for equality (contents), not identity.
        assertEquals("The constructor cache should contain the same entries as the custom map",
                customCache, cacheFromField);

        // Verify that the entry we placed in the map is still present via the field reference
        assertEquals("The entry stored in the custom cache must be retrievable",
                stringCtor, cacheFromField.get("testKey"));
    }
}
