package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.annotation.Annotation;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.reflect.*;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link ReflectionUtils#setClassAnnotationCache(Map)}.
 */
public class ReflectionUtils_setClassAnnotationCache_4_SBDUTest {

    // -------------------------------------------------------------------------
    // Dummy annotation and a class annotated with it
    // -------------------------------------------------------------------------
    @Retention(RetentionPolicy.RUNTIME)
    private @interface MyAnno {
        String value();
    }

    @MyAnno("original")
    private static class AnnotatedClass { }

    /**
     * Creates a proxy instance of {@code MyAnno} that returns the supplied {@code value}
     * from its {@code value()} method. All other {@link Annotation} methods are delegated
     * to the proxy's {@link InvocationHandler} default implementation.
     */
    private static MyAnno createMyAnnoProxy(final String value) {
        InvocationHandler handler = (proxy, method, args) -> {
            if ("value".equals(method.getName()) && args == null) {
                return value;
            }
            // Required for Annotation contract: equals, hashCode, toString, annotationType
            return method.invoke(proxy, args);
        };
        return (MyAnno) Proxy.newProxyInstance(
                MyAnno.class.getClassLoader(),
                new Class<?>[]{MyAnno.class},
                handler);
    }

    @Test
    public void testSetClassAnnotationCache() throws Exception {
        // -----------------------------------------------------------------
        // 1. Prepare a custom cache containing a pre‑populated annotation
        // -----------------------------------------------------------------
        Map<Object, Annotation> customCache = new HashMap<>();
        MyAnno cachedAnno = createMyAnnoProxy("cached");
        customCache.put(AnnotatedClass.class, cachedAnno);

        // -----------------------------------------------------------------
        // 2. Install the custom cache via the method under test
        // -----------------------------------------------------------------
        ReflectionUtils.setClassAnnotationCache(customCache);

        // -----------------------------------------------------------------
        // 3. Verify that the internal static cache now contains our entry.
        //    The implementation may wrap the map, so we compare the entry,
        //    not the map instance itself.
        // -----------------------------------------------------------------
        Field cacheField = ReflectionUtils.class.getDeclaredField("CLASS_ANNOTATION_CACHE");
        cacheField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Object, Annotation> internalCache = (Map<Object, Annotation>) cacheField.get(null);
        assertNotNull("Internal cache should not be null after setting", internalCache);
        assertSame("The cached annotation should be the one we inserted",
                cachedAnno, internalCache.get(AnnotatedClass.class));

        // -----------------------------------------------------------------
        // 4. Ensure that getClassAnnotation returns the cached annotation
        //    rather than the annotation that is actually present on the class.
        // -----------------------------------------------------------------
        MyAnno result = ReflectionUtils.getClassAnnotation(AnnotatedClass.class, MyAnno.class);
        assertSame("ReflectionUtils should return the annotation from the custom cache",
                cachedAnno, result);
        assertEquals("The value of the returned annotation must match the cached one",
                "cached", result.value());
    }
}
