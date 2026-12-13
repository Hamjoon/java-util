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
public class ReflectionUtils_getClassAnnotation_1_SBTest {

    // ----- Test annotation -------------------------------------------------
    @Retention(RetentionPolicy.RUNTIME)
    @Target({ElementType.TYPE})
    public @interface TestAnno {
        String value() default "";
    }

    // ----- Annotated types -------------------------------------------------
    @TestAnno("interface")
    public interface AnnotatedInterface { }

    @TestAnno("class")
    public static class BaseClass { }

    // SubClass does not have the annotation itself, but inherits from BaseClass
    // and implements AnnotatedInterface. According to the algorithm, interfaces
    // are examined before the superclass, so the annotation from the interface
    // should be returned.
    public static class SubClass extends BaseClass implements AnnotatedInterface { }

    @Test
    public void testGetClassAnnotation() {
        // Direct annotation on a class
        TestAnno classAnno = ReflectionUtils.getClassAnnotation(BaseClass.class, TestAnno.class);
        assertNotNull("Annotation should be found on BaseClass", classAnno);
        assertEquals("class", classAnno.value());

        // Direct annotation on an interface
        TestAnno ifaceAnno = ReflectionUtils.getClassAnnotation(AnnotatedInterface.class, TestAnno.class);
        assertNotNull("Annotation should be found on AnnotatedInterface", ifaceAnno);
        assertEquals("interface", ifaceAnno.value());

        // Inherited/implemented case – interface should win over superclass
        TestAnno subAnno = ReflectionUtils.getClassAnnotation(SubClass.class, TestAnno.class);
        assertNotNull("Annotation should be found on SubClass via its interface", subAnno);
        assertEquals("interface", subAnno.value());

        // Negative case – no annotation present
        class Unannotated { }
        TestAnno none = ReflectionUtils.getClassAnnotation(Unannotated.class, TestAnno.class);
        assertNull("No annotation should be found on an unannotated class", none);
    }
}
