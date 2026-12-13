package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.lang.annotation.ElementType;
import java.lang.annotation.Annotation;
import java.lang.reflect.Method;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ReflectionUtils_getMethodAnnotation_8_SUTest {

    // ----- Test annotation -------------------------------------------------
    @Retention(RetentionPolicy.RUNTIME)
    @Target(ElementType.METHOD)
    public @interface TestAnno {
        String value() default "default";
    }

    // ----- Sample class with annotated / non‑annotated methods -------------
    public static class Sample {
        @TestAnno("hello")
        public void annotatedMethod() { }

        public void nonAnnotatedMethod() { }
    }

    @Test
    public void testGetMethodAnnotation() throws Exception {
        // Obtain Method objects via reflection
        Method annotated = Sample.class.getMethod("annotatedMethod");
        Method nonAnnotated = Sample.class.getMethod("nonAnnotatedMethod");

        // 1. Method that carries the annotation – should be returned
        TestAnno anno = ReflectionUtils.getMethodAnnotation(annotated, TestAnno.class);
        assertNotNull("Annotation should be present on annotatedMethod", anno);
        assertThat("Annotation value should match", anno.value(), is("hello"));

        // 2. Method without the annotation – should return null
        TestAnno missing = ReflectionUtils.getMethodAnnotation(nonAnnotated, TestAnno.class);
        assertNull("Annotation should be null for nonAnnotatedMethod", missing);
    }
}
