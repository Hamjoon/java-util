package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class ReflectionUtils_getMethodAnnotation_9_SBUTest {

    // ----- Test annotation -------------------------------------------------
    @Retention(RetentionPolicy.RUNTIME)
    @Target(ElementType.METHOD)
    public @interface MyAnno {
        String value();
    }

    // ----- Superclass with annotated method --------------------------------
    public static class SuperClass {
        @MyAnno("super")
        public void annotatedMethod() { }
    }

    // ----- Subclass that overrides the method without annotation ------------
    public static class SubClass extends SuperClass {
        @Override
        public void annotatedMethod() { }
    }

    // ----- Interface with a default annotated method ------------------------
    public interface AnnotatedInterface {
        @MyAnno("interface")
        default void defaultAnnotatedMethod() { }
    }

    // ----- Class that implements the interface but does not override ----------
    public static class ImplClass implements AnnotatedInterface { }

    // ----- Class with a method that has no annotation ------------------------
    public static class NoAnnoClass {
        public void plainMethod() { }
    }

    @Test
    public void testGetMethodAnnotation() throws Exception {
        // 1. Annotation inherited from superclass
        Method subMethod = SubClass.class.getDeclaredMethod("annotatedMethod");
        MyAnno superAnno = ReflectionUtils.getMethodAnnotation(subMethod, MyAnno.class);
        assertNotNull("Annotation should be found on superclass method", superAnno);
        assertEquals("super", superAnno.value());

        // 2. Annotation obtained from a default method in an interface
        Method ifaceMethod = ImplClass.class.getMethod("defaultAnnotatedMethod");
        MyAnno ifaceAnno = ReflectionUtils.getMethodAnnotation(ifaceMethod, MyAnno.class);
        assertNotNull("Annotation should be found on interface default method", ifaceAnno);
        assertEquals("interface", ifaceAnno.value());

        // 3. No annotation present
        Method plainMethod = NoAnnoClass.class.getDeclaredMethod("plainMethod");
        MyAnno none = ReflectionUtils.getMethodAnnotation(plainMethod, MyAnno.class);
        assertNull("No annotation should be returned when none is present", none);
    }
}
