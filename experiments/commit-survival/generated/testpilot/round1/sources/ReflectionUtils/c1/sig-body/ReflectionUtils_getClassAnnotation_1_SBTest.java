package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.lang.annotation.ElementType;

public class ReflectionUtils_getClassAnnotation_1_SBTest {

    // ----- Test annotation -------------------------------------------------
    @Retention(RetentionPolicy.RUNTIME)
    @Target(ElementType.TYPE)
    public @interface MyAnno {
        String value();
    }

    // ----- Types used for testing -----------------------------------------

    // Interface annotated with MyAnno
    @MyAnno("interface")
    public interface AnnotatedInterface {}

    // Base class implements the annotated interface (no direct annotation)
    public static class Base implements AnnotatedInterface {}

    // Subclass of Base – should inherit the annotation via the interface
    public static class Sub extends Base {}

    // Superclass directly annotated
    @MyAnno("super")
    public static class SuperAnnotated {}

    // Subclass of the annotated superclass – should inherit the annotation
    public static class Sub2 extends SuperAnnotated {}

    // Class with no annotation anywhere in its hierarchy
    public static class NoAnno {}

    // ----- The single test method ------------------------------------------

    @Test
    public void testGetClassAnnotation() {
        // 1. Annotation discovered via an implemented interface
        MyAnno viaInterface = ReflectionUtils.getClassAnnotation(Sub.class, MyAnno.class);
        assertNotNull("Annotation should be found via interface", viaInterface);
        assertEquals("interface", viaInterface.value());

        // 2. Annotation discovered on a superclass
        MyAnno viaSuperclass = ReflectionUtils.getClassAnnotation(Sub2.class, MyAnno.class);
        assertNotNull("Annotation should be found on superclass", viaSuperclass);
        assertEquals("super", viaSuperclass.value());

        // 3. No annotation present in the hierarchy
        MyAnno none = ReflectionUtils.getClassAnnotation(NoAnno.class, MyAnno.class);
        assertNull("No annotation should be returned when none is present", none);
    }
}
