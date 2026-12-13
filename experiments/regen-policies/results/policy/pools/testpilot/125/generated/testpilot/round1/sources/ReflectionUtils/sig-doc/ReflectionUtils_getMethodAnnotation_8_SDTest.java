package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Annotation;
import java.lang.reflect.Method;

/**
 * Tests for {@link ReflectionUtils#getMethodAnnotation(java.lang.reflect.Method, Class)}.
 */
public class ReflectionUtils_getMethodAnnotation_8_SDTest {

    // ----- Test annotation -------------------------------------------------
    @Retention(RetentionPolicy.RUNTIME)
    public @interface MyAnno {
        String value() default "default";
    }

    // ----- Test hierarchy --------------------------------------------------
    public interface BaseInterface {
        @MyAnno("interface")
        void foo();
    }

    public static class SuperClass implements BaseInterface {
        @MyAnno("super")
        public void foo() { }
    }

    public static class SubClass extends SuperClass {
        // No annotation here – should be discovered in the hierarchy
        public void foo() { }
    }

    @Test
    public void testGetMethodAnnotation() throws Exception {
        // 1) Normal lookup – annotation should be found in the superclass
        Method subMethod = SubClass.class.getMethod("foo");
        MyAnno anno = ReflectionUtils.getMethodAnnotation(subMethod, MyAnno.class);
        assertNotNull("Annotation should be found in the inheritance hierarchy", anno);
        assertEquals("super", anno.value());

        // 2) Null method argument – should throw IllegalArgumentException
        try {
            ReflectionUtils.getMethodAnnotation(null, MyAnno.class);
            fail("Expected IllegalArgumentException for null method");
        } catch (IllegalArgumentException expected) {
            // expected
        }

        // 3) Null annotation class argument – should also throw IllegalArgumentException
        try {
            ReflectionUtils.getMethodAnnotation(subMethod, null);
            fail("Expected IllegalArgumentException for null annotation class");
        } catch (IllegalArgumentException expected) {
            // expected
        }
    }
}
