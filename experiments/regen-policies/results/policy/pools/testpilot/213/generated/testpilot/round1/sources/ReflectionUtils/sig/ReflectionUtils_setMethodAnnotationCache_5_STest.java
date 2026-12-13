package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import java.lang.annotation.Annotation;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.HashMap;
import java.util.Map;
import static org.junit.Assert.*;

public class ReflectionUtils_setMethodAnnotationCache_5_STest {

    @Test
    public void testSetMethodAnnotationCache() throws Exception {
        // Prepare two distinct maps to use as caches
        Map<Object, Annotation> firstCache = new HashMap<>();
        Map<Object, Annotation> secondCache = new HashMap<>();

        // Invoke the method under test with the first map
        ReflectionUtils.setMethodAnnotationCache(firstCache);

        // Locate the static field inside ReflectionUtils that holds the cache.
        // The exact field name is not part of the contract, so we locate the first
        // static field whose type is assignable from java.util.Map.
        Field cacheField = null;
        for (Field f : ReflectionUtils.class.getDeclaredFields()) {
            if (Modifier.isStatic(f.getModifiers()) && Map.class.isAssignableFrom(f.getType())) {
                cacheField = f;
                break;
            }
        }
        assertNotNull("Unable to locate the static Map field inside ReflectionUtils", cacheField);
        cacheField.setAccessible(true);

        // Verify that the internal cache now references the first map we supplied
        Object internalCache = cacheField.get(null);
        assertSame("The internal cache should be the same instance as the first map supplied",
                firstCache, internalCache);

        // Now replace the cache with a second map and verify the change
        ReflectionUtils.setMethodAnnotationCache(secondCache);
        Object updatedCache = cacheField.get(null);
        assertSame("The internal cache should be updated to the second map supplied",
                secondCache, updatedCache);
    }
}
