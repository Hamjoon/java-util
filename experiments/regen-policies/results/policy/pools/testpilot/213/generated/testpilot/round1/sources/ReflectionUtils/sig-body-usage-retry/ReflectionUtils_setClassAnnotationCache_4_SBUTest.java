package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.lang.annotation.Annotation;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link ReflectionUtils#setClassAnnotationCache(java.util.Map)}.
 */
public class ReflectionUtils_setClassAnnotationCache_4_SBUTest {

    // Dummy annotation used for the test
    @Retention(RetentionPolicy.RUNTIME)
    public @interface DummyAnnotation {
        String value() default "default";
    }

    // A class that is NOT annotated – we will rely on the cache to supply the annotation
    public static class DummyClass {
    }

    // A class that IS annotated – we use it only to obtain a real annotation instance
    @DummyAnnotation(value = "real")
    public static class AnnotatedDummy {
    }

    @Test
    public void testSetClassAnnotationCache() throws Exception {
        // Obtain a real annotation instance from AnnotatedDummy
        DummyAnnotation realAnnotation = AnnotatedDummy.class.getAnnotation(DummyAnnotation.class);
        assertNotNull("Pre‑condition: real annotation must be present", realAnnotation);

        /*
         * The internal cache used by ReflectionUtils is a map of:
         *   Class<?>                     ->   Map<Class<? extends Annotation>, Annotation>
         * Therefore we must build a cache with that exact structure.
         */
        Map<Class<?>, Map<Class<? extends Annotation>, Annotation>> customCache = new HashMap<>();

        // inner map that holds the annotation type -> annotation instance for DummyClass
        Map<Class<? extends Annotation>, Annotation> inner = new HashMap<>();
        inner.put(DummyAnnotation.class, realAnnotation);
        customCache.put(DummyClass.class, inner);

        // Install the custom cache
        ReflectionUtils.setClassAnnotationCache(customCache);

        // 1. Verify that getClassAnnotation now returns the cached annotation for DummyClass
        DummyAnnotation cachedResult = ReflectionUtils.getClassAnnotation(DummyClass.class, DummyAnnotation.class);
        assertSame("The annotation returned should be the one stored in the custom cache",
                realAnnotation, cachedResult);

        // 2. Verify that the internal static cache field actually holds our map (or a thread‑safe wrapper around it)
        Field cacheField = ReflectionUtils.class.getDeclaredField("CLASS_ANNOTATION_CACHE");
        cacheField.setAccessible(true);
        Object internalCacheObj = cacheField.get(null);
        assertTrue("Internal cache should be a Map", internalCacheObj instanceof Map);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Map<Class<? extends Annotation>, Annotation>> internalCache =
                (Map<Class<?>, Map<Class<? extends Annotation>, Annotation>>) internalCacheObj;

        // The internal cache must contain the entry we put in
        assertThat("Internal cache must contain the expected entry",
                internalCache, Matchers.hasEntry(DummyClass.class, inner));
    }
}
