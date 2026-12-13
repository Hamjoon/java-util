package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests the {@code ReflectionUtils#setConstructorCache(Map<Object, Constructor<?>>)} method.
 * The test verifies that the internal static cache field is replaced by the supplied map
 * and that the reference is preserved (i.e., subsequent modifications to the supplied map
 * are visible through the internal cache).
 */
public class ReflectionUtils_setConstructorCache_6_STest {

    @Test
    public void testSetConstructorCache() throws Exception {
        // Prepare a custom cache map with a single entry.
        Map<Object, Constructor<?>> customCache = new HashMap<>();
        Constructor<?> stringCtor = String.class.getDeclaredConstructor(String.class);
        customCache.put("String(String)", stringCtor);

        // Invoke the method under test.
        ReflectionUtils.setConstructorCache(customCache);

        // Obtain the private static field that holds the cache.
        // The field name has changed in different library versions, so try both possibilities.
        Field cacheField;
        try {
            cacheField = ReflectionUtils.class.getDeclaredField("constructorCache");
        } catch (NoSuchFieldException e) {
            // Fallback for older/newer versions where the field is named differently.
            cacheField = ReflectionUtils.class.getDeclaredField("constructorCacheMap");
        }
        cacheField.setAccessible(true);
        Object fieldValue = cacheField.get(null); // static field, so instance is null

        // Verify that the field now references the exact map we supplied.
        assertSame(
                "The internal constructorCache should be the same instance as the supplied map",
                customCache,
                fieldValue
        );

        // Modify the original map after the call and ensure the internal cache reflects the change.
        Constructor<?> intCtor = Integer.class.getDeclaredConstructor(int.class);
        customCache.put("Integer(int)", intCtor);

        @SuppressWarnings("unchecked")
        Map<Object, Constructor<?>> cacheFromField = (Map<Object, Constructor<?>>) fieldValue;

        assertTrue(
                "The internal cache should contain the newly added entry",
                cacheFromField.containsKey("Integer(int)")
        );
        assertEquals(
                "The constructor stored in the cache must match the one we added",
                intCtor,
                cacheFromField.get("Integer(int)")
        );
    }
}
