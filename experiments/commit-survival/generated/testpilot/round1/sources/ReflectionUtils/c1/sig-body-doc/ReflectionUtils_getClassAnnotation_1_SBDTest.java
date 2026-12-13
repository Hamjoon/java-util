package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

/**
 * Tests for {@link ReflectionUtils#getClassAnnotation(Class, Class)}.
 */
public class ReflectionUtils_getClassAnnotation_1_SBDTest {

    // ----- Test annotation -------------------------------------------------
    @Retention(RetentionPolicy.RUNTIME)
    public @interface MyAnno {
        String value() default "";
    }

    // ----- Hierarchy where the annotation is on a superclass -------------
    @MyAnno("super")
    public static class SuperClass { }

    public static class SubClass extends SuperClass { }

    // ----- Hierarchy where the annotation is on an interface -------------
    @MyAnno("iface")
    public interface AnnotatedInterface { }

    public interface ChildInterface extends AnnotatedInterface { }

    public static class ImplClass implements ChildInterface { }

    // ----- Class with no annotation anywhere -------------------------------
    public static class NoAnnoClass { }

    @Test
    public void testGetClassAnnotation() {
        // 1. Annotation should be found on the superclass
        MyAnno fromSuper = ReflectionUtils.getClassAnnotation(SubClass.class, MyAnno.class);
        assertNotNull("Annotation from superclass should be returned", fromSuper);
        assertEquals("super", fromSuper.value());

        // 2. Annotation should be found on an implemented interface (through inheritance)
        MyAnno fromIface = ReflectionUtils.getClassAnnotation(ImplClass.class, MyAnno.class);
        assertNotNull("Annotation from interface should be returned", fromIface);
        assertEquals("iface", fromIface.value());

        // 3. No annotation present anywhere – should return null
        MyAnno none = ReflectionUtils.getClassAnnotation(NoAnnoClass.class, MyAnno.class);
        assertNull("No annotation should be found", none);
    }
}
