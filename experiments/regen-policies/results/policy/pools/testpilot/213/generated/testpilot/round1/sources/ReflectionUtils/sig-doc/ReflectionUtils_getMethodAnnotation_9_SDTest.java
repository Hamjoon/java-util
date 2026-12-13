package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.lang.annotation.ElementType;
import java.lang.reflect.Method;

/**
 * Tests for {@link ReflectionUtils#getMethodAnnotation(java.lang.reflect.Method, Class)}.
 */
public class ReflectionUtils_getMethodAnnotation_9_SDTest {

    // ----- Test annotation -------------------------------------------------
    @Retention(RetentionPolicy.RUNTIME)
    @Target(ElementType.METHOD)
    public @interface MyAnno {
        String value();
    }

    // ----- Interface with annotated method ---------------------------------
    public interface BaseInterface {
        @MyAnno("interface")
        void doSomething(String arg);
    }

    // ----- Superclass that implements the interface but does NOT re‑annotate ---
    public static class SuperClass implements BaseInterface {
        @Override
        public void doSomething(String arg) {
            // no annotation here
        }
    }

    // ----- Subclass that overrides the method without annotation -------------
    public static class SubClass extends SuperClass {
        @Override
        public void doSomething(String arg) {
            // still no annotation
        }
    }

    // ----- Subclass that overrides the method and adds its own annotation -----
    public static class SubClassWithOwnAnno extends SuperClass {
        @Override
        @MyAnno("class")
        public void doSomething(String arg) {
            // own annotation
        }
    }

    @Test
    public void testGetMethodAnnotation() throws Exception {
        // 1) Annotation should be found on the interface when the concrete method lacks it
        Method subMethod = SubClass.class.getMethod("doSomething", String.class);
        MyAnno annoFromInterface = ReflectionUtils.getMethodAnnotation(subMethod, MyAnno.class);
        assertNotNull("Annotation should be discovered on the interface", annoFromInterface);
        assertEquals("interface", annoFromInterface.value());

        // 2) When the concrete method has its own annotation, that one wins
        Method subOwnAnnoMethod = SubClassWithOwnAnno.class.getMethod("doSomething", String.class);
        MyAnno annoFromClass = ReflectionUtils.getMethodAnnotation(subOwnAnnoMethod, MyAnno.class);
        assertNotNull("Annotation should be discovered on the concrete method", annoFromClass);
        assertEquals("class", annoFromClass.value());

        // 3) No annotation present at any level → null
        Method objectMethod = Object.class.getMethod("toString");
        MyAnno noAnno = ReflectionUtils.getMethodAnnotation(objectMethod, MyAnno.class);
        assertNull("No annotation should be found for Object.toString()", noAnno);

        // 4) IllegalArgumentException when either argument is null
        try {
            ReflectionUtils.getMethodAnnotation(null, MyAnno.class);
            fail("Expected IllegalArgumentException for null method");
        } catch (IllegalArgumentException ignored) {
        }

        try {
            ReflectionUtils.getMethodAnnotation(subMethod, null);
            fail("Expected IllegalArgumentException for null annotation class");
        } catch (IllegalArgumentException ignored) {
        }
    }
}
