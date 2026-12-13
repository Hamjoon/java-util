package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;

import java.lang.annotation.Annotation;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.reflect.Method;
import java.lang.reflect.Field;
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

        // 3. Verify that the internal static cache field now references our custom map
        Field cacheField = ReflectionUtils.class.getDeclaredField("methodAnnotationCache");
        cacheField.setAccessible(true);
        Object internalCache = cacheField.get(null);
        assertSame("The internal cache should be the custom map we supplied", customCache, internalCache);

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
