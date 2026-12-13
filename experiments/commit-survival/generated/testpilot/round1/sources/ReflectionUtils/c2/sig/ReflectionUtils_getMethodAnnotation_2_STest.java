package com.cedarsoftware.util;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.annotation.Annotation;
import java.lang.reflect.Method;

public class ReflectionUtils_getMethodAnnotation_2_STest {

    // Simple test class with annotated and non‑annotated methods
    private static class Sample {
        @Deprecated
        public void annotatedMethod() { }

        public void plainMethod() { }
    }

    @Test
    public void testGetMethodAnnotation() throws Exception {
        // Obtain Method objects via reflection
        Method annotated = Sample.class.getMethod("annotatedMethod");
        Method plain = Sample.class.getMethod("plainMethod");

        // Verify that the annotation is found on the annotated method
        Deprecated deprecatedAnno = ReflectionUtils.getMethodAnnotation(annotated, Deprecated.class);
        assertNotNull("Annotation should be present on annotatedMethod", deprecatedAnno);
        // The returned annotation should be the same instance that Java reflection would return
        assertSame("Returned annotation should match the one from Method#getAnnotation",
                annotated.getAnnotation(Deprecated.class), deprecatedAnno);

        // Verify that no annotation is returned for a method without the annotation
        Deprecated missingAnno = ReflectionUtils.getMethodAnnotation(plain, Deprecated.class);
        assertNull("Annotation should be null for plainMethod", missingAnno);
    }
}
