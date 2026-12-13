package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.lang.annotation.ElementType;
import java.lang.annotation.Annotation;
import java.lang.reflect.Method;

public class ReflectionUtils_getMethodAnnotation_8_SBTest {

    // ----- Test annotation -------------------------------------------------
    @Retention(RetentionPolicy.RUNTIME)
    @Target(ElementType.METHOD)
    public @interface MyAnno {
        String value() default "";
    }

    // ----- Classes / interfaces used in the test ---------------------------
    static class SuperClass {
        @MyAnno("super")
        public void annotatedMethod() {}
    }

    static class SubClass extends SuperClass {
        @Override
        public void annotatedMethod() {} // no annotation here, should inherit
    }

    interface MyInterface {
        @MyAnno("iface")
        void ifaceMethod();
    }

    static class ImplClass implements MyInterface {
        public void ifaceMethod() {} // no annotation here, should inherit from interface
    }

    static class NoAnnoClass {
        public void plainMethod() {}
    }

    // ----- The single test method -----------------------------------------
    @Test
    public void testGetMethodAnnotation() throws Exception {
        // Direct annotation on method
        Method direct = SuperClass.class.getMethod("annotatedMethod");
        MyAnno directAnno = ReflectionUtils.getMethodAnnotation(direct, MyAnno.class);
        assertNotNull("Annotation should be found on SuperClass method", directAnno);
        assertEquals("super", directAnno.value());

        // Inherited annotation from superclass
        Method inherited = SubClass.class.getMethod("annotatedMethod");
        MyAnno inheritedAnno = ReflectionUtils.getMethodAnnotation(inherited, MyAnno.class);
        assertNotNull("Annotation should be inherited from SuperClass", inheritedAnno);
        assertEquals("super", inheritedAnno.value());

        // Inherited annotation from interface
        Method iface = ImplClass.class.getMethod("ifaceMethod");
        MyAnno ifaceAnno = ReflectionUtils.getMethodAnnotation(iface, MyAnno.class);
        assertNotNull("Annotation should be inherited from MyInterface", ifaceAnno);
        assertEquals("iface", ifaceAnno.value());

        // No annotation present
        Method none = NoAnnoClass.class.getMethod("plainMethod");
        MyAnno noneAnno = ReflectionUtils.getMethodAnnotation(none, MyAnno.class);
        assertNull("No annotation should be returned when none is present", noneAnno);
    }
}
