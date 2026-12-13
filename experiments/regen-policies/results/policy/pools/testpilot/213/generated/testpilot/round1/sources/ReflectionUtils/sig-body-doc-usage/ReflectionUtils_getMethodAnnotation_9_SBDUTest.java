package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;

import java.lang.annotation.Annotation;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class ReflectionUtils_getMethodAnnotation_9_SBDUTest {

    // ----- Test annotation -------------------------------------------------
    @Retention(RetentionPolicy.RUNTIME)
    public @interface TestAnno { }

    // ----- Interface with an annotated method -------------------------------
    public interface ITest {
        @TestAnno
        void annotatedInterfaceMethod();

        void nonAnnotatedInterfaceMethod();
    }

    // ----- Superclass with an annotated method ------------------------------
    public static class SuperClass {
        @TestAnno
        public void annotatedSuperMethod() { }

        public void nonAnnotatedSuperMethod() { }
    }

    // ----- Subclass that overrides the methods without re‑annotating --------
    public static class SubClass extends SuperClass implements ITest {
        @Override
        public void annotatedInterfaceMethod() { }

        @Override
        public void nonAnnotatedInterfaceMethod() { }

        @Override
        public void annotatedSuperMethod() { }

        public void ownMethod() { }
    }

    @Test
    public void testGetMethodAnnotation() throws Exception {
        // 1. Annotation inherited from interface
        Method ifaceMethod = SubClass.class.getMethod("annotatedInterfaceMethod");
        TestAnno annoFromInterface = ReflectionUtils.getMethodAnnotation(ifaceMethod, TestAnno.class);
        assertNotNull("Annotation should be found on interface method", annoFromInterface);
        assertEquals(TestAnno.class, annoFromInterface.annotationType());

        // 2. Annotation inherited from superclass
        Method superMethod = SubClass.class.getMethod("annotatedSuperMethod");
        TestAnno annoFromSuper = ReflectionUtils.getMethodAnnotation(superMethod, TestAnno.class);
        assertNotNull("Annotation should be found on superclass method", annoFromSuper);
        assertEquals(TestAnno.class, annoFromSuper.annotationType());

        // 3. No annotation present anywhere
        Method ownMethod = SubClass.class.getMethod("ownMethod");
        assertNull("No annotation should be returned for a method without any",
                ReflectionUtils.getMethodAnnotation(ownMethod, TestAnno.class));

        // 4. IllegalArgumentException when method argument is null
        try {
            ReflectionUtils.getMethodAnnotation(null, TestAnno.class);
            fail("Expected IllegalArgumentException for null method");
        } catch (IllegalArgumentException ignored) { }

        // 5. IllegalArgumentException when annotation class argument is null
        try {
            ReflectionUtils.getMethodAnnotation(ifaceMethod, null);
            fail("Expected IllegalArgumentException for null annotation class");
        } catch (IllegalArgumentException ignored) { }
    }
}
