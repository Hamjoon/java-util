package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.lang.annotation.ElementType;

/**
 * Tests for {@link ReflectionUtils#getClassAnnotation(Class, Class)}.
 */
public class ReflectionUtils_getClassAnnotation_7_SBDUTest {

    // ----- Test annotation -------------------------------------------------
    @Retention(RetentionPolicy.RUNTIME)
    @Target(ElementType.TYPE)
    public @interface MyAnno { }

    // ----- Test hierarchy --------------------------------------------------
    @MyAnno
    static class BaseClass { }

    static class SubClass extends BaseClass { }

    @MyAnno
    static interface AnnotatedInterface { }

    static class ImplClass implements AnnotatedInterface { }

    static class NoAnnotationClass { }

    @Test
    public void testGetClassAnnotation() {
        // 1. Direct annotation on the class
        MyAnno baseAnno = ReflectionUtils.getClassAnnotation(BaseClass.class, MyAnno.class);
        assertNotNull("BaseClass should have MyAnno", baseAnno);
        assertEquals("Annotation type must be MyAnno", MyAnno.class, baseAnno.annotationType());

        // 2. Inherited annotation from superclass
        MyAnno subAnno = ReflectionUtils.getClassAnnotation(SubClass.class, MyAnno.class);
        assertNotNull("SubClass should inherit MyAnno from BaseClass", subAnno);
        // The proxy instances are not guaranteed to be the same object, but they must be equal
        assertEquals("Inherited annotation must be of the same type", baseAnno.annotationType(), subAnno.annotationType());

        // 3. Annotation present on an implemented interface
        MyAnno ifaceAnno = ReflectionUtils.getClassAnnotation(ImplClass.class, MyAnno.class);
        assertNotNull("ImplClass should obtain MyAnno from AnnotatedInterface", ifaceAnno);
        assertEquals("Interface‑derived annotation must be of type MyAnno", MyAnno.class, ifaceAnno.annotationType());

        // 4. No annotation anywhere in the hierarchy
        MyAnno noneAnno = ReflectionUtils.getClassAnnotation(NoAnnotationClass.class, MyAnno.class);
        assertNull("NoAnnotationClass should return null when annotation is absent", noneAnno);

        // 5. Null class argument – should return null (per implementation)
        MyAnno nullClassAnno = ReflectionUtils.getClassAnnotation(null, MyAnno.class);
        assertNull("Passing null as classToCheck must return null", nullClassAnno);

        // 6. Null annotation class – must throw IllegalArgumentException
        try {
            ReflectionUtils.getClassAnnotation(BaseClass.class, null);
            fail("Calling getClassAnnotation with null annoClass should throw IllegalArgumentException");
        } catch (IllegalArgumentException expected) {
            // expected path
        }
    }
}
