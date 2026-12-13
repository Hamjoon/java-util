package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.lang.annotation.ElementType;

import static org.junit.Assert.*;

public class ReflectionUtils_getClassAnnotation_7_SDUTest {

    // ----- Test annotation -------------------------------------------------
    @Retention(RetentionPolicy.RUNTIME)
    @Target(ElementType.TYPE)
    public @interface MyAnno {
        String value();
    }

    // ----- Annotated types -------------------------------------------------
    @MyAnno("interface")
    public interface AnnotatedInterface { }

    @MyAnno("super")
    public static class SuperClass implements AnnotatedInterface { }

    public static class SubClass extends SuperClass { }

    // ----- The test --------------------------------------------------------
    @Test
    public void testGetClassAnnotation() {
        // 1. Verify IllegalArgumentException for null arguments
        try {
            ReflectionUtils.getClassAnnotation(null, MyAnno.class);
            fail("Expected IllegalArgumentException when classToCheck is null");
        } catch (IllegalArgumentException ignored) { }

        try {
            ReflectionUtils.getClassAnnotation(SubClass.class, null);
            fail("Expected IllegalArgumentException when annoClass is null");
        } catch (IllegalArgumentException ignored) { }

        // 2. Retrieve the annotation – should find the one on SuperClass
        MyAnno first = ReflectionUtils.getClassAnnotation(SubClass.class, MyAnno.class);
        assertNotNull("Annotation should be found on superclass", first);
        assertEquals("super", first.value());

        // 3. Retrieve again – the result should be cached (same instance)
        MyAnno second = ReflectionUtils.getClassAnnotation(SubClass.class, MyAnno.class);
        assertSame("Cached annotation instance should be returned", first, second);
    }
}
