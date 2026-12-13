package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.annotation.Annotation;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.lang.reflect.Method;
import java.util.Map;

import static org.junit.Assert.assertSame;

/**
 * Tests for {@link ReflectionUtils#setMethodAnnotationCache(Map)}.
 *
 * The original test accessed a private field that no longer exists.
 * This version verifies the behaviour of the public API instead:
 * after installing a custom cache, {@link ReflectionUtils#getMethodAnnotation(Method, Class)}
 * must return the annotation supplied by that cache.
 */
public class ReflectionUtils_setMethodAnnotationCache_5_SDTest {

    /** Simple annotation used for the test. */
    @Retention(RetentionPolicy.RUNTIME)
    @Target(ElementType.METHOD)
    private @interface DummyAnnotation {
        String value() default "default";
    }

    /** Class containing a method annotated with {@link DummyAnnotation}. */
    private static class DummyClass {
        @DummyAnnotation("test-value")
        public void annotatedMethod() {
            // no‑op
        }
    }

    @Test
    public void testSetMethodAnnotationCache() throws Exception {
        // ------------------------------------------------------------
        // Arrange: obtain the method and its original annotation,
        //          then create a mock cache that returns that annotation.
        // ------------------------------------------------------------
        Method method = DummyClass.class.getMethod("annotatedMethod");
        DummyAnnotation originalAnnotation = method.getAnnotation(DummyAnnotation.class);

        @SuppressWarnings("unchecked")
        Map<Method, Annotation[]> mockCache = Mockito.mock(Map.class);
        // The cache is expected to store an array of annotations per method.
        Mockito.when(mockCache.get(method)).thenReturn(new Annotation[]{originalAnnotation});

        // ------------------------------------------------------------
        // Act: install the mock cache via the public API.
        // ------------------------------------------------------------
        ReflectionUtils.setMethodAnnotationCache(mockCache);

        // ------------------------------------------------------------
        // Assert: the utility should now retrieve the annotation from the
        //         custom cache we supplied.
        // ------------------------------------------------------------
        DummyAnnotation cachedAnnotation = ReflectionUtils.getMethodAnnotation(method, DummyAnnotation.class);
        assertSame("Annotation should be retrieved from the custom cache",
                originalAnnotation, cachedAnnotation);
    }
}
