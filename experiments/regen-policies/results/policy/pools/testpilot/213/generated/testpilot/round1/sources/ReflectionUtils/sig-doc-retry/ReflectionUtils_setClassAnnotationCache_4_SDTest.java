package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.annotation.Annotation;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.Map;

import static org.junit.Assert.*;

public class ReflectionUtils_setClassAnnotationCache_4_SDTest {

    @Test
    public void testSetClassAnnotationCache() throws Exception {
        // -----------------------------------------------------------------
        // 1️⃣  Create a mock Map that will act as the custom cache.
        // -----------------------------------------------------------------
        @SuppressWarnings("unchecked")
        Map<Object, Annotation> mockCache = Mockito.mock(Map.class);

        // -----------------------------------------------------------------
        // 2️⃣  Locate the *exact* static field that holds the class‑annotation
        //     cache inside ReflectionUtils.
        // -----------------------------------------------------------------
        Field cacheField = null;

        // First try the field name that the library uses (it is called
        // "classAnnotationCache" in the current version of ReflectionUtils).
        try {
            cacheField = ReflectionUtils.class.getDeclaredField("classAnnotationCache");
        } catch (NoSuchFieldException ignored) {
            // If the name ever changes, fall back to a heuristic that looks for a
            // static field whose type is assignable from java.util.Map.
            for (Field f : ReflectionUtils.class.getDeclaredFields()) {
                if (Modifier.isStatic(f.getModifiers()) && Map.class.isAssignableFrom(f.getType())) {
                    cacheField = f;
                    break;
                }
            }
        }

        assertNotNull("Unable to locate the class‑annotation cache field in ReflectionUtils",
                cacheField);
        cacheField.setAccessible(true);

        // -----------------------------------------------------------------
        // 3️⃣  Verify that the current cache instance is *not* the mock we just
        //     created.
        // -----------------------------------------------------------------
        Object originalCache = cacheField.get(null);
        assertNotSame("Original cache should not be the mock before setting", mockCache, originalCache);

        // -----------------------------------------------------------------
        // 4️⃣  Call the method under test.
        // -----------------------------------------------------------------
        ReflectionUtils.setClassAnnotationCache(mockCache);

        // -----------------------------------------------------------------
        // 5️⃣  Confirm that the static field now references the mock cache.
        // -----------------------------------------------------------------
        Object updatedCache = cacheField.get(null);
        assertSame("Cache field should be replaced with the mock after setClassAnnotationCache",
                mockCache, updatedCache);
    }
}
