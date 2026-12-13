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

public class ReflectionUtils_getMethodAnnotation_8_SBDUTest {

    // ----- Test annotation -------------------------------------------------
    @Retention(RetentionPolicy.RUNTIME)
    @Target(ElementType.METHOD)
    public @interface MyAnno {
        String value();
    }

    // ----- Interface with annotated methods --------------------------------
    public interface IParent {
        @MyAnno("interface-foo")
        void foo();                     // will be overridden in subclass (no annotation)

        @MyAnno("interface-baz")
        void baz();                     // NOT overridden – should be found on the interface
    }

    // ----- Superclass with annotated method --------------------------------
    public static class SuperClass implements IParent {
        @MyAnno("super-foo")
        public void foo() { }            // overrides IParent.foo, but annotation is on superclass

        // inherit baz() from IParent unchanged – provide a concrete implementation
        public void baz() { }            // no annotation here, just satisfies the interface contract
    }

    // ----- Subclass that overrides foo without annotation -------------------
    public static class SubClass extends SuperClass {
        @Override
        public void foo() { }            // no annotation here
    }

    @Test
    public void testGetMethodAnnotation() throws Exception {
        // 1. Annotation should be found on the superclass when the overriding method lacks it
        Method overriddenMethod = SubClass.class.getDeclaredMethod("foo");
        MyAnno annoFromSuper = ReflectionUtils.getMethodAnnotation(overriddenMethod, MyAnno.class);
        assertNotNull("Annotation from superclass should be returned", annoFromSuper);
        assertEquals("super-foo", annoFromSuper.value());

        // 2. The same annotation instance should be returned on a second call (cache test)
        MyAnno annoFromSuperSecond = ReflectionUtils.getMethodAnnotation(overriddenMethod, MyAnno.class);
        assertSame("Cached annotation instance should be returned", annoFromSuper, annoFromSuperSecond);

        // 3. Annotation on an interface method that is NOT overridden should be found directly
        Method interfaceMethod = SubClass.class.getMethod("baz"); // inherited from IParent
        MyAnno annoFromInterface = ReflectionUtils.getMethodAnnotation(interfaceMethod, MyAnno.class);
        assertNotNull("Annotation from interface should be returned", annoFromInterface);
        assertEquals("interface-baz", annoFromInterface.value());

        // 4. Verify IllegalArgumentException for null method argument
        try {
            ReflectionUtils.getMethodAnnotation(null, MyAnno.class);
            fail("Expected IllegalArgumentException for null method");
        } catch (IllegalArgumentException expected) {
            // expected
        }

        // 5. Verify IllegalArgumentException for null annotation class argument
        try {
            ReflectionUtils.getMethodAnnotation(overriddenMethod, null);
            fail("Expected IllegalArgumentException for null annotation class");
        } catch (IllegalArgumentException expected) {
            // expected
        }
    }
}
