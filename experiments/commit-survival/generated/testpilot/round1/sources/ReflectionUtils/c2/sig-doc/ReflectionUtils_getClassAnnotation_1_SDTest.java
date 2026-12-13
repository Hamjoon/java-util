package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.lang.annotation.ElementType;

import static org.junit.Assert.*;

public class ReflectionUtils_getClassAnnotation_1_SDTest {

    // ----- Test annotation -------------------------------------------------
    @Retention(RetentionPolicy.RUNTIME)
    @Target(ElementType.TYPE)
    public @interface MyAnno {
        String value();
    }

    // ----- Classes / interfaces used for the test -------------------------

    @MyAnno("BaseClass")
    public static class BaseClass { }

    public static class SubClass extends BaseClass { }

    @MyAnno("InterfaceA")
    public interface InterfaceA { }

    public interface InterfaceB extends InterfaceA { }

    public static class ImplClass implements InterfaceB { }

    public static class NoAnnoClass { }

    // ----- The single test method -----------------------------------------

    @Test
    public void testGetClassAnnotation() {
        // 1. Annotation present on a superclass
        MyAnno fromSuper = ReflectionUtils.getClassAnnotation(SubClass.class, MyAnno.class);
        assertNotNull("Annotation should be found on superclass", fromSuper);
        assertEquals("BaseClass", fromSuper.value());

        // 2. Annotation present on a super‑interface (via interface inheritance)
        MyAnno fromInterface = ReflectionUtils.getClassAnnotation(ImplClass.class, MyAnno.class);
        assertNotNull("Annotation should be found on super‑interface", fromInterface);
        assertEquals("InterfaceA", fromInterface.value());

        // 3. No annotation anywhere in the hierarchy
        MyAnno none = ReflectionUtils.getClassAnnotation(NoAnnoClass.class, MyAnno.class);
        assertNull("No annotation should be found", none);
    }
}
