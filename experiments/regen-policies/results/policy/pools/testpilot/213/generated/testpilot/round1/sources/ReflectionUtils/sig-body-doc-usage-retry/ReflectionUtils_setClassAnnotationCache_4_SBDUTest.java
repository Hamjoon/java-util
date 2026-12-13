package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;

import java.lang.annotation.Annotation;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.reflect.*;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.Assert.*;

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
     * from its {@code value()} method. All other {@link Annotation} methods are handled
     * in a minimal way sufficient for the test.
     */
    private static MyAnno createMyAnnoProxy(final String value) {
        InvocationHandler handler = (proxy, method, args) -> {
            String name = method.getName();

            // The value we want to control
            if ("value".equals(name) && (args == null || args.length == 0)) {
                return value;
            }

            // Required Annotation contract methods
            if ("annotationType".equals(name) && (args == null || args.length == 0)) {
                return MyAnno.class;
            }
            if ("toString".equals(name) && (args == null || args.length == 0)) {
                return "@" + MyAnno.class.getName() + "(value=" + value + ")";
            }
            if ("hashCode".equals(name) && (args == null || args.length == 0)) {
                return value.hashCode();
            }
            if ("equals".equals(name) && args != null && args.length == 1) {
                Object other = args[0];
                if (other == proxy) {
                    return true;
                }
                if (other instanceof Annotation) {
                    try {
                        Method otherValue = other.getClass().getMethod("value");
                        Object otherVal = otherValue.invoke(other);
                        return value.equals(otherVal);
                    } catch (Exception ignored) {
                    }
                }
                return false;
            }

            // Fallback – should never be reached in this test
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
        //    The field is an AtomicReference<Map<...>>, so we need to unwrap it.
        // -----------------------------------------------------------------
        Field cacheField = ReflectionUtils.class.getDeclaredField("CLASS_ANNOTATION_CACHE");
        cacheField.setAccessible(true);
        @SuppressWarnings("unchecked")
        AtomicReference<Map<Object, Annotation>> ref =
                (AtomicReference<Map<Object, Annotation>>) cacheField.get(null);
        assertNotNull("AtomicReference wrapper should not be null", ref);

        Map<Object, Annotation> internalCache = ref.get();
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
