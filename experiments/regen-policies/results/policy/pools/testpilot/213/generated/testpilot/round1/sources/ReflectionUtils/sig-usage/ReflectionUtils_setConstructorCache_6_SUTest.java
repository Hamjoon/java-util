package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.util.Map;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Predicate;

import static org.junit.Assert.*;

public class ReflectionUtils_setConstructorCache_6_SUTest {

    @Test
    public void testSetConstructorCache() throws Exception {
        // ------------------------------------------------------------
        // 1. Create a custom cache and install it via the public API.
        // ------------------------------------------------------------
        Map<Object, Constructor<?>> customCache = new ConcurrentHashMap<>();
        ReflectionUtils.setConstructorCache(customCache);

        // ------------------------------------------------------------
        // 2. Locate the private static field that holds the cache.
        //    The field name is not part of the public contract, so we
        //    discover it by scanning all declared fields of the class.
        // ------------------------------------------------------------
        Field cacheField = null;
        List<Field> fields = ReflectionUtils.getDeclaredFields(
                ReflectionUtils.class,
                (Predicate<Field>) f -> Map.class.isAssignableFrom(f.getType())
        );

        for (Field f : fields) {
            if (f.getName().toLowerCase().contains("constructor")) {
                cacheField = f;
                break;
            }
        }

        assertNotNull("Unable to locate the constructor cache field inside ReflectionUtils", cacheField);
        cacheField.setAccessible(true);

        // ------------------------------------------------------------
        // 3. Verify that the static field now references the exact map
        //    we supplied (identity comparison, not just equality).
        // ------------------------------------------------------------
        Object fieldValue = cacheField.get(null); // static field → null instance
        assertSame("ReflectionUtils should store the exact map passed to setConstructorCache",
                customCache, fieldValue);
    }
}
