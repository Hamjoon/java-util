package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.lang.annotation.ElementType;
import java.lang.reflect.Method;

public class ReflectionUtils_getMethodAnnotation_9_SUTest {

    // ----- Test annotation -------------------------------------------------
    @Retention(RetentionPolicy.RUNTIME)
    @Target(ElementType.METHOD)
    public @interface TestAnno {
        String value() default "";
    }

    // ----- Sample class with annotated / non‑annotated methods -------------
    public static class Sample {
        @TestAnno("hello")
        public void annotatedMethod() { }

        public void plainMethod() { }
    }

    @Test
    public void testGetMethodAnnotation() throws Exception {
        // Obtain Method objects
        Method annotated = Sample.class.getMethod("annotatedMethod");
        Method plain = Sample.class.getMethod("plainMethod");

        // Positive case: annotation present
        TestAnno anno = ReflectionUtils.getMethodAnnotation(annotated, TestAnno.class);
        assertNotNull("Annotation should be found on annotatedMethod", anno);
        assertThat("Annotation value should match", anno.value(), Matchers.is("hello"));

        // Negative case: annotation absent
        TestAnno missing = ReflectionUtils.getMethodAnnotation(plain, TestAnno.class);
        assertNull("Annotation should be null when not present", missing);
    }
}
