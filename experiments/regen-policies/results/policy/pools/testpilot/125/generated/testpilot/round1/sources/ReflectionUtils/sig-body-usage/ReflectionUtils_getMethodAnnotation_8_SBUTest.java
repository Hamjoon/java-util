package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.lang.annotation.ElementType;
import java.lang.reflect.Method;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ReflectionUtils_getMethodAnnotation_8_SBUTest {

    // ----- Test annotation -------------------------------------------------
    @Retention(RetentionPolicy.RUNTIME)
    @Target(ElementType.METHOD)
    public @interface MyAnno {
        String value();
    }

    // ----- Test hierarchy --------------------------------------------------
    public static class SuperClass {
        @MyAnno("super")
        public void annotatedMethod() {}
    }

    public static class SubClass extends SuperClass {
        // overrides without annotation
        @Override
        public void annotatedMethod() {}
    }

    // ----- Test interface --------------------------------------------------
    public interface MyInterface {
        @MyAnno("iface")
        void ifaceMethod();
    }

    public static class ImplClass implements MyInterface {
        // implements without annotation
        @Override
        public void ifaceMethod() {}
    }

    // ----- No‑annotation control -------------------------------------------
    public static class NoAnnoClass {
        public void plainMethod() {}
    }

    @Test
    public void testGetMethodAnnotation() throws Exception {
        // 1. Direct annotation on a method
        Method superMethod = SuperClass.class.getDeclaredMethod("annotatedMethod");
        MyAnno superAnno = ReflectionUtils.getMethodAnnotation(superMethod, MyAnno.class);
        assertNotNull("Annotation should be found on SuperClass method", superAnno);
        assertThat(superAnno.value(), is("super"));

        // 2. Inherited annotation from superclass (override without annotation)
        Method subMethod = SubClass.class.getDeclaredMethod("annotatedMethod");
        MyAnno subAnno = ReflectionUtils.getMethodAnnotation(subMethod, MyAnno.class);
        assertNotNull("Annotation should be inherited from SuperClass", subAnno);
        assertThat(subAnno.value(), is("super"));

        // 3. Annotation declared on an interface method
        Method ifaceMethod = MyInterface.class.getMethod("ifaceMethod");
        MyAnno ifaceAnno = ReflectionUtils.getMethodAnnotation(ifaceMethod, MyAnno.class);
        assertNotNull("Annotation should be present on interface method", ifaceAnno);
        assertThat(ifaceAnno.value(), is("iface"));

        // 4. Implementation class inherits interface annotation
        Method implMethod = ImplClass.class.getMethod("ifaceMethod");
        MyAnno implAnno = ReflectionUtils.getMethodAnnotation(implMethod, MyAnno.class);
        assertNotNull("Annotation should be inherited from interface", implAnno);
        assertThat(implAnno.value(), is("iface"));

        // 5. No annotation present anywhere
        Method plainMethod = NoAnnoClass.class.getDeclaredMethod("plainMethod");
        MyAnno none = ReflectionUtils.getMethodAnnotation(plainMethod, MyAnno.class);
        assertNull("No annotation should be returned when none is present", none);
    }
}
