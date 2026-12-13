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
        Map<Object, Annotation> spyCache = Mockito.spy(new HashMap<>());

        // Replace the internal cache with our spy
        ReflectionUtils.setClassAnnotationCache(spyCache);

        // First lookup – cache miss, should compute annotation and store it
        MyAnno first = ReflectionUtils.getClassAnnotation(AnnotatedClass.class, MyAnno.class);
        assertNotNull("Annotation should be found on first lookup", first);

        // Verify that the cache was queried and then populated
        Mockito.verify(spyCache).get(AnnotatedClass.class);
        Mockito.verify(spyCache).put(AnnotatedClass.class, first);

        // Second lookup – should hit the cache, no additional put
        MyAnno second = ReflectionUtils.getClassAnnotation(AnnotatedClass.class, MyAnno.class);
        assertSame("Second lookup should return the same cached instance", first, second);

        // Verify cache interactions: get called twice (once per lookup), put only once
        Mockito.verify(spyCache, Mockito.times(2)).get(AnnotatedClass.class);
        Mockito.verify(spyCache, Mockito.times(1)).put(Mockito.eq(AnnotatedClass.class), Mockito.any());
    }
}
