package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.annotation.Annotation;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.lang.annotation.ElementType;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

import static org.junit.Assert.*;

public class ReflectionUtils_setClassAnnotationCache_4_SDUTest {

    // Simple runtime annotation for testing
    @Retention(RetentionPolicy.RUNTIME)
    @Target(ElementType.TYPE)
    public @interface MyAnno {}

    // Class annotated with the test annotation
    @MyAnno
    public static class AnnotatedClass {}

    @Test
    public void testSetClassAnnotationCache() {
        // Create a spy around a real HashMap so we can verify interactions
        @SuppressWarnings("unchecked")
        Map<Object, Annotation> spyCache = Mockito.spy(new HashMap<>());

        // Replace the internal cache with our spy
        ReflectionUtils.setClassAnnotationCache(spyCache);

        // First lookup – cache miss, should compute annotation and store it
        MyAnno first = ReflectionUtils.getClassAnnotation(AnnotatedClass.class, MyAnno.class);
        assertNotNull("Annotation should be found on first lookup", first);

        // Verify that computeIfAbsent was invoked once for the first lookup
        Mockito.verify(spyCache, Mockito.times(1))
               .computeIfAbsent(Mockito.any(), Mockito.<Function<Object, Annotation>>any());

        // Second lookup – should hit the cache, no additional computation
        MyAnno second = ReflectionUtils.getClassAnnotation(AnnotatedClass.class, MyAnno.class);
        assertSame("Second lookup should return the same cached instance", first, second);

        // Verify computeIfAbsent was invoked a total of two times (once per lookup)
        Mockito.verify(spyCache, Mockito.times(2))
               .computeIfAbsent(Mockito.any(), Mockito.<Function<Object, Annotation>>any());

        // No direct put/get calls should have been made because the implementation uses computeIfAbsent
        Mockito.verify(spyCache, Mockito.never()).put(Mockito.any(), Mockito.any());
        Mockito.verify(spyCache, Mockito.never()).get(Mockito.any());
    }
}
