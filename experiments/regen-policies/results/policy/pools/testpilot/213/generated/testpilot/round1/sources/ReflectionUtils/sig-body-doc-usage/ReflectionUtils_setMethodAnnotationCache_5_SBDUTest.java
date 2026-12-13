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
        // 1. Create a fresh, mutable cache implementation.
        Map<Object, Annotation> customCache = new HashMap<>();

        // 2. Install the custom cache into ReflectionUtils.
        ReflectionUtils.setMethodAnnotationCache(customCache);

        // 3. Obtain the method that carries the test annotation.
        Method method = Dummy.class.getMethod("annotatedMethod");

        // 4. Verify the cache is empty before any lookup.
        assertTrue("Cache should start empty", customCache.isEmpty());

        // 5. Trigger a lookup via ReflectionUtils – this should populate the cache.
        MyAnno anno = ReflectionUtils.getMethodAnnotation(method, MyAnno.class);

        // 6. Basic sanity checks on the returned annotation.
        assertNotNull("Annotation should be retrieved", anno);
        assertEquals("hello", anno.value());

        // 7. Confirm that the custom cache now holds the expected entry.
        assertTrue("Cache must contain the method as a key after lookup", customCache.containsKey(method));
        Annotation cached = customCache.get(method);
        assertSame("Cached annotation must be the same instance returned by getMethodAnnotation", anno, cached);
    }
}
