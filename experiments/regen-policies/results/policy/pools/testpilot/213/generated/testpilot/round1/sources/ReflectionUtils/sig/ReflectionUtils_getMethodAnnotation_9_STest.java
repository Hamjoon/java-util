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

public class ReflectionUtils_getMethodAnnotation_9_STest {

    // Simple runtime annotation for testing
    @Retention(RetentionPolicy.RUNTIME)
    @Target(ElementType.METHOD)
    public @interface MyAnno {
        String value() default "default";
    }

    // Class containing methods with and without the test annotation
    public static class TestClass {
        @MyAnno("test")
        public void annotatedMethod() { }

        public void plainMethod() { }
    }

    @Test
    public void testGetMethodAnnotation() throws Exception {
        // Obtain Method objects via reflection
        Method annotated = TestClass.class.getMethod("annotatedMethod");
        Method plain = TestClass.class.getMethod("plainMethod");

        // Verify that the annotation is correctly retrieved
        MyAnno found = ReflectionUtils.getMethodAnnotation(annotated, MyAnno.class);
        assertNotNull("Annotation should be found on annotatedMethod", found);
        assertEquals("Annotation value should match", "test", found.value());

        // Verify that a method without the annotation returns null
        MyAnno missing = ReflectionUtils.getMethodAnnotation(plain, MyAnno.class);
        assertNull("No annotation should be returned for plainMethod", missing);
    }
}
