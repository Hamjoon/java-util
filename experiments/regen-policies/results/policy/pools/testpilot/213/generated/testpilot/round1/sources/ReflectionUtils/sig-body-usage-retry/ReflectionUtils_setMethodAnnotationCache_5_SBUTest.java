package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.annotation.*;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;

public class ReflectionUtils_setMethodAnnotationCache_5_SBUTest {

    @Retention(RetentionPolicy.RUNTIME)
    @Target(ElementType.METHOD)
    private @interface DummyAnno {}

    private static class DummyClass {
        @DummyAnno
        public void annotatedMethod() {}
    }

    @Test
    public void testSetMethodAnnotationCache() throws Exception {
        // Obtain the Method object for the annotated method
        Method method = DummyClass.class.getMethod("annotatedMethod");
        DummyAnno originalAnno = method.getAnnotation(DummyAnno.class);
        assertNotNull("Method should be annotated with DummyAnno", originalAnno);

        // Build a custom cache containing the method‑annotation pair
        Map<Object, Annotation> customCache = new HashMap<>();
        customCache.put(method, originalAnno);

        // Install the custom cache via the method under test
        ReflectionUtils.setMethodAnnotationCache(customCache);

        // Verify that the public API now returns the cached annotation.
        // The implementation may return a new proxy instance, so we compare by equality.
        DummyAnno cachedAnno = ReflectionUtils.getMethodAnnotation(method, DummyAnno.class);
        assertEquals("The annotation returned by getMethodAnnotation must be equal to the one stored in the cache",
                originalAnno, cachedAnno);

        // Inspect the private static cache field to ensure it was swapped correctly
        java.lang.reflect.Field cacheField = ReflectionUtils.class.getDeclaredField("METHOD_ANNOTATION_CACHE");
        cacheField.setAccessible(true);
        Object internalCache = cacheField.get(null);
        assertTrue("Internal cache field should hold a Map", internalCache instanceof Map);
        @SuppressWarnings("unchecked")
        Map<Object, Annotation> internalMap = (Map<Object, Annotation>) internalCache;

        // The internal map may be wrapped for thread‑safety, but it must contain our entry
        assertTrue("Internal cache must contain the method key", internalMap.containsKey(method));
        assertEquals("Internal cache must contain an annotation equal to the one we put in",
                originalAnno, internalMap.get(method));
    }
}
