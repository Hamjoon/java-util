package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.lang.annotation.ElementType;

import static org.junit.Assert.*;

public class ReflectionUtils_getClassAnnotation_7_SBUTest {

    // ----- Test annotation -------------------------------------------------
    @Retention(RetentionPolicy.RUNTIME)
    @Target(ElementType.TYPE)
    public @interface MyAnnotation {
        String value() default "";
    }

    // ----- Classes used in the test ---------------------------------------
    @MyAnnotation("annotated")
    public static class AnnotatedClass {
    }

    public static class NonAnnotatedClass {
    }

    @Test
    public void testGetClassAnnotation() {
        // Positive case – annotation present on the class
        MyAnnotation present = ReflectionUtils.getClassAnnotation(AnnotatedClass.class, MyAnnotation.class);
        assertNotNull("Annotation should be found on AnnotatedClass", present);
        assertEquals("annotated", present.value());

        // Negative case – class has no such annotation
        MyAnnotation absent = ReflectionUtils.getClassAnnotation(NonAnnotatedClass.class, MyAnnotation.class);
        assertNull("Annotation should be null for NonAnnotatedClass", absent);

        // Null class argument – should return null without throwing
        MyAnnotation nullClassResult = ReflectionUtils.getClassAnnotation(null, MyAnnotation.class);
        assertNull("Annotation should be null when classToCheck is null", nullClassResult);

        // Null annotation class argument – should throw a NullPointerException
        try {
            ReflectionUtils.getClassAnnotation(AnnotatedClass.class, null);
            fail("Expected NullPointerException when annoClass is null");
        } catch (NullPointerException | IllegalArgumentException e) {
            // Expected – the exact exception type depends on the internal Convention.throwIfNull implementation
        }
    }
}
