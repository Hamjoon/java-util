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

/**
 * Tests for {@link ReflectionUtils#getMethodAnnotation(java.lang.reflect.Method, Class)}.
 */
public class ReflectionUtils_getMethodAnnotation_9_SBTest {

    // -------------------------------------------------------------------------
    // Test annotation used for the verification
    // -------------------------------------------------------------------------
    @Retention(RetentionPolicy.RUNTIME)
    @Target(ElementType.METHOD)
    private @interface TestAnno {
        String value() default "";
    }

    // -------------------------------------------------------------------------
    // Helper types for the test scenarios
    // -------------------------------------------------------------------------
    private static class SuperClass {
        @TestAnno("super")
        public void foo() { }
    }

    private static class SubClass extends SuperClass {
        @Override
        public void foo() { } // no annotation – should inherit from SuperClass
    }

    private interface IInterface {
        @TestAnno("iface")
        void bar();
    }

    private static class Impl implements IInterface {
        @Override
        public void bar() { } // no annotation – should be found on the interface
    }

    private static class NoAnno {
        public void baz() { } // never annotated
    }

    // -------------------------------------------------------------------------
    // The single test method exercising several paths of getMethodAnnotation
    // -------------------------------------------------------------------------
    @Test
    public void testGetMethodAnnotation() throws Exception {
        // 1. Annotation inherited from a superclass
        Method subFoo = SubClass.class.getDeclaredMethod("foo");
        TestAnno annoFromSuper = ReflectionUtils.getMethodAnnotation(subFoo, TestAnno.class);
        assertThat("Annotation should be inherited from SuperClass", annoFromSuper, Matchers.notNullValue());
        assertThat(annoFromSuper.value(), Matchers.is("super"));

        // 2. Annotation found on an implemented interface
        Method implBar = Impl.class.getDeclaredMethod("bar");
        TestAnno annoFromInterface = ReflectionUtils.getMethodAnnotation(implBar, TestAnno.class);
        assertThat("Annotation should be found on the interface", annoFromInterface, Matchers.notNullValue());
        assertThat(annoFromInterface.value(), Matchers.is("iface"));

        // 3. No annotation present anywhere in the hierarchy
        Method noAnnoMethod = NoAnno.class.getDeclaredMethod("baz");
        TestAnno missingAnno = ReflectionUtils.getMethodAnnotation(noAnnoMethod, TestAnno.class);
        assertThat("No annotation should be found", missingAnno, Matchers.nullValue());
    }
}
