package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.lang.annotation.ElementType;

import static org.junit.Assert.*;

public class ReflectionUtils_getClassAnnotation_7_SBDTest {

    // ----- Test annotation -------------------------------------------------
    @Retention(RetentionPolicy.RUNTIME)
    @Target(ElementType.TYPE)
    public @interface MyAnno {
        String value() default "test";
    }

    // ----- Test classes ----------------------------------------------------
    @MyAnno
    static class BaseAnnotated { }

    static class Derived extends BaseAnnotated { }

    static class Unannotated { }

    @MyAnno
    interface InterfaceAnnotated { }

    static class ImplementsAnnotatedInterface implements InterfaceAnnotated { }

    // ----- The single test method -------------------------------------------
    @Test
    public void testGetClassAnnotation() {
        // Direct annotation on the class
        MyAnno direct = ReflectionUtils.getClassAnnotation(BaseAnnotated.class, MyAnno.class);
        assertNotNull("Annotation should be found on BaseAnnotated", direct);
        assertEquals("test", direct.value());

        // Inherited annotation from superclass
        MyAnno inherited = ReflectionUtils.getClassAnnotation(Derived.class, MyAnno.class);
        assertNotNull("Annotation should be inherited from BaseAnnotated", inherited);
        assertEquals(direct, inherited); // same annotation instance (cached)

        // Annotation found on an implemented interface
        MyAnno fromInterface = ReflectionUtils.getClassAnnotation(ImplementsAnnotatedInterface.class, MyAnno.class);
        assertNotNull("Annotation should be found on InterfaceAnnotated", fromInterface);
        assertEquals("test", fromInterface.value());

        // No annotation present anywhere in the hierarchy
        assertNull("No annotation should be returned for Unannotated", ReflectionUtils.getClassAnnotation(Unannotated.class, MyAnno.class));

        // Null class argument returns null (method guards against NPE)
        assertNull("Null class argument should yield null", ReflectionUtils.getClassAnnotation(null, MyAnno.class));

        // Null annotation class should throw IllegalArgumentException
        try {
            ReflectionUtils.getClassAnnotation(BaseAnnotated.class, null);
            fail("Expected IllegalArgumentException when annoClass is null");
        } catch (IllegalArgumentException expected) {
            // expected path
        }
    }
}
