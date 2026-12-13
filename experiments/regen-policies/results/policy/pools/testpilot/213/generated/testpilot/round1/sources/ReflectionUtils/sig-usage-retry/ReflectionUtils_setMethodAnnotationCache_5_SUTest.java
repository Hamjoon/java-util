package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.lang.annotation.ElementType;
import java.lang.annotation.Annotation;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ReflectionUtils_setMethodAnnotationCache_5_SUTest {

    // ----- Test annotation and dummy class -------------------------------------------------
    @Retention(RetentionPolicy.RUNTIME)
    @Target(ElementType.METHOD)
    public @interface TestAnno {
        String value() default "";
    }

    public static class Dummy {
        @TestAnno("original")
        public void annotatedMethod() { }
    }
    // -------------------------------------------------------------------------------------

    @Test
    public void testSetMethodAnnotationCache() throws Exception {
        // Obtain the Method object we will use as a cache key
        Method method = Dummy.class.getMethod("annotatedMethod");

        // Create a mock annotation that will be stored in the cache
        TestAnno mockAnno = mock(TestAnno.class);
        when(mockAnno.value()).thenReturn("mocked");

        /*
         * ReflectionUtils caches annotations per‑method **and** per‑annotation‑type.
         * The internal cache therefore has the shape:
         *
         *   Map<Method, Map<Class<? extends Annotation>, Annotation>>
         *
         * The original test supplied a Map<Method, Annotation>, which the utility
         * ignored, causing the real annotation to be returned.  We build the
         * correctly‑shaped cache here.
         */
        Map<Method, Map<Class<? extends Annotation>, Annotation>> cache = new HashMap<>();

        Map<Class<? extends Annotation>, Annotation> perMethod = new HashMap<>();
        perMethod.put(TestAnno.class, mockAnno);
        cache.put(method, perMethod);

        // Inject the custom cache via the static setter
        ReflectionUtils.setMethodAnnotationCache(cache);

        // Retrieve the annotation through ReflectionUtils – it should come from our cache
        TestAnno result = ReflectionUtils.getMethodAnnotation(method, TestAnno.class);
        assertSame("The annotation returned should be the one stored in the custom cache", mockAnno, result);
        // Verify that the mock's behavior is intact
        assertEquals("mocked", result.value());

        // Clean‑up: restore the original cache (optional, but good practice for isolated tests)
        ReflectionUtils.setMethodAnnotationCache(null);
    }
}
