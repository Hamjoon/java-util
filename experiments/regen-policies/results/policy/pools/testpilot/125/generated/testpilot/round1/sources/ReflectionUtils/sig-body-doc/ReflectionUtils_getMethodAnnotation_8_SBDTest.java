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

public class ReflectionUtils_getMethodAnnotation_8_SBDTest {

    // ----- Test annotation -------------------------------------------------
    @Retention(RetentionPolicy.RUNTIME)
    @Target(ElementType.METHOD)
    public @interface MyAnno {
        String value() default "";
    }

    // ----- Test hierarchy --------------------------------------------------
    public interface I {
        @MyAnno("iface")
        void foo();
    }

    public static class Base {
        @MyAnno("base")
        public void foo() {}
    }

    public static class Sub extends Base implements I {
        // No annotation here – should inherit from Base
        @Override
        public void foo() {}
    }

    public static class Impl implements I {
        // No annotation here – should inherit from interface I
        @Override
        public void foo() {}
    }

    // ----- The single test method -------------------------------------------
    @Test
    public void testGetMethodAnnotation() throws Exception {
        // 1. Annotation inherited from superclass (Base)
        Method subMethod = Sub.class.getMethod("foo");
        MyAnno annoFromBase = ReflectionUtils.getMethodAnnotation(subMethod, MyAnno.class);
        assertNotNull("Annotation should be found on superclass", annoFromBase);
        assertEquals("base", annoFromBase.value());

        // 2. Annotation inherited from interface (I)
        Method implMethod = Impl.class.getMethod("foo");
        MyAnno annoFromInterface = ReflectionUtils.getMethodAnnotation(implMethod, MyAnno.class);
        assertNotNull("Annotation should be found on interface", annoFromInterface);
        assertEquals("iface", annoFromInterface.value());

        // 3. IllegalArgumentException when method is null
        try {
            ReflectionUtils.getMethodAnnotation(null, MyAnno.class);
            fail("Expected IllegalArgumentException for null method");
        } catch (IllegalArgumentException e) {
            // expected
        }

        // 4. IllegalArgumentException when annotation class is null
        try {
            ReflectionUtils.getMethodAnnotation(subMethod, null);
            fail("Expected IllegalArgumentException for null annotation class");
        } catch (IllegalArgumentException e) {
            // expected
        }

        // 5. Cache sanity – second call returns the same instance (no NPE, same value)
        MyAnno secondCall = ReflectionUtils.getMethodAnnotation(subMethod, MyAnno.class);
        assertNotNull("Second call should also return an annotation", secondCall);
        assertEquals("base", secondCall.value());
    }
}
