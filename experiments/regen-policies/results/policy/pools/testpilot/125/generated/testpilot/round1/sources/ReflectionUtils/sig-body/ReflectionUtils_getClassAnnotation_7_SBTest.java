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
public class ReflectionUtils_getClassAnnotation_7_SBTest {

    // Simple runtime annotation for testing
    @Retention(RetentionPolicy.RUNTIME)
    @Target(ElementType.TYPE)
    public @interface MyAnno {
        String value() default "default";
    }

    // Class annotated with MyAnno
    @MyAnno("hello")
    public static class AnnotatedClass {
    }

    // Class without any annotation
    public static class NonAnnotatedClass {
    }

    @Test
    public void testGetClassAnnotation() {
        // 1. Annotation present on the class
        MyAnno present = ReflectionUtils.getClassAnnotation(AnnotatedClass.class, MyAnno.class);
        assertNotNull("Annotation should be found on AnnotatedClass", present);
        assertEquals("Annotation value should match", "hello", present.value());

        // 2. No annotation on the class
        MyAnno absent = ReflectionUtils.getClassAnnotation(NonAnnotatedClass.class, MyAnno.class);
        assertNull("Annotation should be null for NonAnnotatedClass", absent);

        // 3. Null class argument should return null (no NPE)
        MyAnno nullClass = ReflectionUtils.getClassAnnotation(null, MyAnno.class);
        assertNull("Annotation should be null when classToCheck is null", nullClass);
    }
}
