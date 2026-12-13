package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.lang.annotation.ElementType;
import java.lang.reflect.Method;
import static org.junit.Assert.*;

public class ReflectionUtils_getMethodAnnotation_2_STest {

    // Simple runtime annotation for testing
    @Retention(RetentionPolicy.RUNTIME)
    @Target(ElementType.METHOD)
    public @interface MyAnno {
        String value();
    }

    // Class containing methods to be inspected
    public static class TestClass {
        @MyAnno("annotated")
        public void annotatedMethod() { }

        public void plainMethod() { }
    }

    @Test
    public void testGetMethodAnnotation() throws Exception {
        // Obtain the Method objects via reflection
        Method annotated = TestClass.class.getMethod("annotatedMethod");
        Method plain = TestClass.class.getMethod("plainMethod");

        // Verify that the annotation is correctly retrieved for the annotated method
        MyAnno anno = ReflectionUtils.getMethodAnnotation(annotated, MyAnno.class);
        assertNotNull("Annotation should be present on annotatedMethod", anno);
        assertEquals("annotated", anno.value());

        // Verify that no annotation is returned for a method without the annotation
        MyAnno missing = ReflectionUtils.getMethodAnnotation(plain, MyAnno.class);
        assertNull("Annotation should be null for plainMethod", missing);
    }
}
