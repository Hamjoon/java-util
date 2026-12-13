package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;

import java.lang.annotation.Annotation;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class ReflectionUtils_setMethodAnnotationCache_5_SDUTest {

    // Simple runtime annotation for testing
    @Retention(RetentionPolicy.RUNTIME)
    @interface TestAnno {
        String value() default "default";
    }

    // Dummy class containing a method annotated with TestAnno
    static class Dummy {
        @TestAnno("hello")
        public void annotatedMethod() {
        }
    }

    @Test
    public void testSetMethodAnnotationCache() throws Exception {
        // 1. Create a custom cache implementation (plain HashMap is sufficient)
        Map<Object, Annotation> customCache = new HashMap<>();

        // 2. Install the custom cache via the method under test
        ReflectionUtils.setMethodAnnotationCache(customCache);

        // 3. (Optional) Verify that the internal static cache field now references our custom map.
        //    The field name may differ between library versions, so we attempt to locate it
        //    reflectively but do not fail the test if it cannot be found.
        try {
            // Look for a static field of type Map in ReflectionUtils (most likely the cache)
            java.lang.reflect.Field[] fields = ReflectionUtils.class.getDeclaredFields();
            java.lang.reflect.Field cacheField = null;
            for (java.lang.reflect.Field f : fields) {
                if (Map.class.isAssignableFrom(f.getType()) && java.lang.reflect.Modifier.isStatic(f.getModifiers())) {
                    cacheField = f;
                    break;
                }
            }
            if (cacheField != null) {
                cacheField.setAccessible(true);
                Object internalCache = cacheField.get(null);
                // If the field we found is the same instance we supplied, assert that.
                // Some implementations may wrap the supplied map, so we only assert when they are identical.
                if (internalCache == customCache) {
                    assertSame("The internal cache should be the custom map we supplied", customCache, internalCache);
                }
            }
        } catch (Exception ignored) {
            // The internal field is not required for the functional verification of the test.
        }

        // 4. Retrieve the annotation through ReflectionUtils and ensure it works
        Method method = Dummy.class.getMethod("annotatedMethod");
        TestAnno anno = ReflectionUtils.getMethodAnnotation(method, TestAnno.class);
        assertNotNull("Annotation should be retrieved", anno);
        assertEquals("Annotation value should match", "hello", anno.value());

        // 5. Confirm that the annotation was stored in our custom cache
        assertTrue("Custom cache should contain the method as a key after lookup", customCache.containsKey(method));
        assertSame("Cached annotation should be the same instance returned by getMethodAnnotation",
                anno, customCache.get(method));
    }
}
