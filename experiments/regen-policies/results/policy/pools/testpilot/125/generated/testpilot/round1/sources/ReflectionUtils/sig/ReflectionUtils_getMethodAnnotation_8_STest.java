package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class ReflectionUtils_getMethodAnnotation_8_STest {

    // ----- Test annotation -------------------------------------------------
    @Retention(RetentionPolicy.RUNTIME)
    @Target(ElementType.METHOD)
    public @interface MyAnno {
        String value();
    }

    // ----- Sample class with annotated / non‑annotated methods -------------
    public static class Sample {
        @MyAnno("hello")
        public void annotatedMethod() {
        }

        public void plainMethod() {
        }
    }

    @Test
    public void testGetMethodAnnotation() throws Exception {
        // Obtain Method objects via reflection
        Method annotated = Sample.class.getMethod("annotatedMethod");
        Method plain = Sample.class.getMethod("plainMethod");

        // Verify that the annotation is correctly retrieved
        MyAnno anno = ReflectionUtils.getMethodAnnotation(annotated, MyAnno.class);
        assertNotNull("Annotation should be present on annotatedMethod", anno);
        assertEquals("Annotation value should match", "hello", anno.value());

        // Verify that a method without the annotation returns null
        MyAnno missing = ReflectionUtils.getMethodAnnotation(plain, MyAnno.class);
        assertNull("Annotation should be null for plainMethod", missing);
    }
}
