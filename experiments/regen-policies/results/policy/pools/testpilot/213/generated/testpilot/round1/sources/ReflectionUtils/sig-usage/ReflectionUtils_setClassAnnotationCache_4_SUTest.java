package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;

import java.lang.annotation.Annotation;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class ReflectionUtils_setClassAnnotationCache_4_SUTest {

    // -------------------------------------------------------------------------
    // Dummy annotation and class used for the test
    // -------------------------------------------------------------------------
    @Retention(RetentionPolicy.RUNTIME)
    private @interface MyAnno {
        String value() default "test";
    }

    @MyAnno
    private static class AnnotatedClass {
    }

    // -------------------------------------------------------------------------
    // The single test method
    // -------------------------------------------------------------------------
    @Test
    public void testSetClassAnnotationCache() throws Exception {
        // 1. Build a custom cache map and put a known entry into it.
        Map<Object, Annotation> customCache = new HashMap<>();
        MyAnno annoInstance = AnnotatedClass.class.getAnnotation(MyAnno.class);
        assertNotNull("Annotation instance should be present on AnnotatedClass", annoInstance);
        customCache.put(AnnotatedClass.class, annoInstance);

        // 2. Install the custom cache via the public API.
        ReflectionUtils.setClassAnnotationCache(customCache);

        // 3. Verify that the internal static cache field now references the same map.
        //    The field name in ReflectionUtils is expected to be "classAnnotationCache".
        Field cacheField;
        try {
            cacheField = ReflectionUtils.class.getDeclaredField("classAnnotationCache");
        } catch (NoSuchFieldException e) {
            // If the field name changes, fail the test with a clear message.
            fail("ReflectionUtils does not contain a field named 'classAnnotationCache': " + e);
            return; // unreachable, but required for compilation
        }
        cacheField.setAccessible(true);
        Object internalCache = cacheField.get(null); // static field, so instance is null
        assertSame("The internal cache should be the same instance we supplied", customCache, internalCache);

        // 4. Ensure that the public getter uses the cache we installed.
        //    The getClassAnnotation method should retrieve the annotation from our map.
        MyAnno retrieved = ReflectionUtils.getClassAnnotation(AnnotatedClass.class, MyAnno.class);
        assertSame("The annotation returned by getClassAnnotation should be the one stored in the custom cache",
                annoInstance, retrieved);
    }
}
