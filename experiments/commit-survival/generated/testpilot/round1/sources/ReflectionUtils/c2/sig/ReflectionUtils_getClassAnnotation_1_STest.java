package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.lang.annotation.ElementType;

/**
 * Tests for {@link ReflectionUtils#getClassAnnotation(Class, Class)}.
 */
public class ReflectionUtils_getClassAnnotation_1_STest {

    // Simple runtime annotation for testing
    @Retention(RetentionPolicy.RUNTIME)
    @Target(ElementType.TYPE)
    public @interface MyAnno {
        String value() default "default";
    }

    // Class directly annotated with MyAnno
    @MyAnno("direct")
    public static class DirectAnnotated {}

    // Class without any annotation
    public static class NoAnnotation {}

    @Test
    public void testGetClassAnnotation() {
        // Positive case: annotation present directly on the class
        MyAnno anno = ReflectionUtils.getClassAnnotation(DirectAnnotated.class, MyAnno.class);
        assertNotNull("Annotation should be found on DirectAnnotated", anno);
        assertEquals("direct", anno.value());

        // Negative case: no annotation present
        MyAnno missing = ReflectionUtils.getClassAnnotation(NoAnnotation.class, MyAnno.class);
        assertNull("Annotation should be null for class without MyAnno", missing);
    }
}
