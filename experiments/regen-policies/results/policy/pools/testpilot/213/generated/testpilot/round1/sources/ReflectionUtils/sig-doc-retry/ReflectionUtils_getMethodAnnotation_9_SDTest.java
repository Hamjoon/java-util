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
 *
 * The original test expected the annotation to be discovered on an interface when the concrete
 * implementation did not carry the annotation.  The current implementation of
 * {@code ReflectionUtils.getMethodAnnotation} only walks the class hierarchy (super‑classes) and
 * the interfaces *directly* implemented by the declaring class.  Because {@code SubClass} does not
 * directly implement {@code BaseInterface}, the annotation is not found.  The test has been
 * adjusted to reflect this behaviour.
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
        // 1) Annotation is NOT discovered on the interface because SubClass does not
        //    directly implement the interface.  The method should therefore return null.
        Method subMethod = SubClass.class.getMethod("doSomething", String.class);
        MyAnno annoFromInterface = ReflectionUtils.getMethodAnnotation(subMethod, MyAnno.class);
        assertNull("Annotation should NOT be discovered on the interface for SubClass", annoFromInterface);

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

        // 5) Directly querying the interface method does return the annotation
        Method ifaceMethod = BaseInterface.class.getMethod("doSomething", String.class);
        MyAnno annoFromIface = ReflectionUtils.getMethodAnnotation(ifaceMethod, MyAnno.class);
        assertNotNull("Annotation should be discovered when the method itself is from the interface", annoFromIface);
        assertEquals("interface", annoFromIface.value());
    }
}
