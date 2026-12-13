package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.lang.annotation.ElementType;

import static org.junit.Assert.*;

public class ReflectionUtils_getClassAnnotation_7_SUTest {

    // ----- Test annotation -------------------------------------------------
    @Retention(RetentionPolicy.RUNTIME)
    @Target(ElementType.TYPE)
    public @interface MyAnnotation {
        String value();
    }

    // ----- Classes used for the test ---------------------------------------
    @MyAnnotation("annotated")
    public static class AnnotatedClass {
    }

    public static class NonAnnotatedClass {
    }

    // ----- The single test method -------------------------------------------
    @Test
    public void testGetClassAnnotation() {
        // Positive case – the annotation is present on the class
        MyAnnotation anno = ReflectionUtils.getClassAnnotation(AnnotatedClass.class, MyAnnotation.class);
        assertNotNull("Annotation should be found on AnnotatedClass", anno);
        assertEquals("annotated", anno.value());

        // Negative case – the class has no such annotation
        MyAnnotation missing = ReflectionUtils.getClassAnnotation(NonAnnotatedClass.class, MyAnnotation.class);
        assertNull("Annotation should be null when not present", missing);
    }
}
