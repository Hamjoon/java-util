package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;

import java.lang.annotation.Annotation;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class ReflectionUtils_getMethodAnnotation_9_SDUTest {

    @Retention(RetentionPolicy.RUNTIME)
    private @interface MyAnno {
        String value() default "test";
    }

    private interface BaseInterface {
        @MyAnno
        void doWork(String arg);
    }

    // Made abstract so it doesn't have to provide an implementation of doWork.
    private static abstract class SuperClass implements BaseInterface {
        // inherits the annotated method without overriding
    }

    private static class SubClass extends SuperClass {
        // overrides without its own annotation
        @Override
        public void doWork(String arg) {
            // no annotation here
        }
    }

    private static class DirectAnnoClass {
        @MyAnno("direct")
        public void doWork(String arg) {
            // directly annotated
        }
    }

    @Test
    public void testGetMethodAnnotation() throws Exception {
        // 1. Annotation inherited from interface (through superclass hierarchy)
        Method inheritedMethod = SubClass.class.getMethod("doWork", String.class);
        MyAnno inheritedAnno = ReflectionUtils.getMethodAnnotation(inheritedMethod, MyAnno.class);
        assertNotNull("Annotation should be found on inherited method", inheritedAnno);
        assertEquals("test", inheritedAnno.value());

        // 2. Annotation present directly on the method
        Method directMethod = DirectAnnoClass.class.getMethod("doWork", String.class);
        MyAnno directAnno = ReflectionUtils.getMethodAnnotation(directMethod, MyAnno.class);
        assertNotNull("Direct annotation should be found", directAnno);
        assertEquals("direct", directAnno.value());

        // 3. No annotation present – should return null
        Method objectMethod = Object.class.getMethod("toString");
        Annotation missing = ReflectionUtils.getMethodAnnotation(objectMethod, MyAnno.class);
        assertNull("No annotation should be found on Object.toString()", missing);

        // 4. IllegalArgumentException when method is null
        try {
            ReflectionUtils.getMethodAnnotation(null, MyAnno.class);
            fail("Expected IllegalArgumentException for null method");
        } catch (IllegalArgumentException ignored) {
        }

        // 5. IllegalArgumentException when annotation class is null
        try {
            ReflectionUtils.getMethodAnnotation(directMethod, null);
            fail("Expected IllegalArgumentException for null annotation class");
        } catch (IllegalArgumentException ignored) {
        }
    }
}
