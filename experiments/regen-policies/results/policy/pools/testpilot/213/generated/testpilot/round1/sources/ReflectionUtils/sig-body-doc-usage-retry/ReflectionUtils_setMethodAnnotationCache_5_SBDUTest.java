package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;

import java.lang.annotation.Annotation;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.lang.annotation.ElementType;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class ReflectionUtils_setMethodAnnotationCache_5_SBDUTest {

    @Retention(RetentionPolicy.RUNTIME)
    @Target(ElementType.METHOD)
    public @interface MyAnno {
        String value() default "test";
    }

    public static class Dummy {
        @MyAnno("hello")
        public void annotatedMethod() { }
    }

    @Test
    public void testSetMethodAnnotationCache() throws Exception {
        /* --------------------------------------------------------------
         *  The internal cache used by ReflectionUtils.getMethodAnnotation(...)
         *  is a Map<Method, Map<Class<? extends Annotation>, Annotation>>.
         *  The original test used a Map<Object, Annotation>, which does not
         *  match the expected structure, causing the lookup not to populate
         *  the supplied map.  We therefore create a cache with the correct
         *  generic signature and verify its contents accordingly.
         * -------------------------------------------------------------- */
        Map<Method, Map<Class<? extends Annotation>, Annotation>> customCache = new HashMap<>();

        // Install the custom cache into ReflectionUtils.
        ReflectionUtils.setMethodAnnotationCache(customCache);

        // Obtain the method that carries the test annotation.
        Method method = Dummy.class.getMethod("annotatedMethod");

        // Verify the cache is empty before any lookup.
        assertTrue("Cache should start empty", customCache.isEmpty());

        // Trigger a lookup via ReflectionUtils – this should populate the cache.
        MyAnno anno = ReflectionUtils.getMethodAnnotation(method, MyAnno.class);

        // Basic sanity checks on the returned annotation.
        assertNotNull("Annotation should be retrieved", anno);
        assertEquals("hello", anno.value());

        // Confirm that the custom cache now holds the expected entry.
        assertTrue("Cache must contain the method as a key after lookup", customCache.containsKey(method));

        Map<Class<? extends Annotation>, Annotation> innerMap = customCache.get(method);
        assertNotNull("Inner map for the method must not be null", innerMap);
        assertTrue("Inner map must contain the annotation class as a key", innerMap.containsKey(MyAnno.class));

        Annotation cached = innerMap.get(MyAnno.class);
        assertSame("Cached annotation must be the same instance returned by getMethodAnnotation",
                anno, cached);
    }
}
