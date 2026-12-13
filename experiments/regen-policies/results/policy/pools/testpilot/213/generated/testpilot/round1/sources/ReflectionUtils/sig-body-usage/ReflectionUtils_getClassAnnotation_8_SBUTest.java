package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import static org.junit.Assert.*;

public class ReflectionUtils_getClassAnnotation_8_SBUTest {

    // ----- test annotation -------------------------------------------------
    @Retention(RetentionPolicy.RUNTIME)
    @Target(ElementType.TYPE)
    public @interface MyAnno {
        String value();
    }

    // ----- classes used in the test ----------------------------------------
    @MyAnno("test")
    public static class AnnotatedClass {
    }

    public static class NotAnnotatedClass {
    }

    // ----- the single test method -------------------------------------------
    @Test
    public void testGetClassAnnotation() {
        // 1. null class should return null
        assertNull("When classToCheck is null the result must be null",
                ReflectionUtils.getClassAnnotation(null, MyAnno.class));

        // 2. class without the annotation should return null
        assertNull("Class without the annotation must return null",
                ReflectionUtils.getClassAnnotation(NotAnnotatedClass.class, MyAnno.class));

        // 3. correctly annotated class returns the annotation instance
        MyAnno anno = ReflectionUtils.getClassAnnotation(AnnotatedClass.class, MyAnno.class);
        assertNotNull("Annotated class must return a non‑null annotation", anno);
        assertEquals("Annotation value must match the declared value", "test", anno.value());

        // 4. caching: a second call returns the *same* instance (reference equality)
        MyAnno annoAgain = ReflectionUtils.getClassAnnotation(AnnotatedClass.class, MyAnno.class);
        assertSame("Subsequent calls must return the cached annotation instance", anno, annoAgain);
    }
}
