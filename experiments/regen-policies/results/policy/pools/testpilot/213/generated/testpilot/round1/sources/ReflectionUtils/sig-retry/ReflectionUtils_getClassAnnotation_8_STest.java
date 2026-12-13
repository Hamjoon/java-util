package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.lang.annotation.ElementType;
import java.lang.annotation.Inherited;

/**
 * Tests for {@link ReflectionUtils#getClassAnnotation(Class, Class)}.
 */
public class ReflectionUtils_getClassAnnotation_8_STest {

    // ---------- Annotations used in the test ----------
    @Inherited
    @Retention(RetentionPolicy.RUNTIME)
    @Target(ElementType.TYPE)
    public @interface InheritedAnno {
        String value() default "inherited";
    }

    @Retention(RetentionPolicy.RUNTIME)
    @Target(ElementType.TYPE)
    public @interface NonInheritedAnno {
        String value() default "nonInherited";
    }

    // ---------- Classes used in the test ----------
    @InheritedAnno("super")
    @NonInheritedAnno("super")
    public static class SuperClass {
    }

    public static class SubClass extends SuperClass {
    }

    public static class UnrelatedClass {
    }

    // ---------- The test ----------
    @Test
    public void testGetClassAnnotation() {
        // Direct annotation on the class itself
        InheritedAnno superInherited = ReflectionUtils.getClassAnnotation(SuperClass.class, InheritedAnno.class);
        assertThat("SuperClass should have InheritedAnno", superInherited, notNullValue());
        assertThat(superInherited.value(), is("super"));

        NonInheritedAnno superNonInherited = ReflectionUtils.getClassAnnotation(SuperClass.class, NonInheritedAnno.class);
        assertThat("SuperClass should have NonInheritedAnno", superNonInherited, notNullValue());
        assertThat(superNonInherited.value(), is("super"));

        // Inherited annotation should be visible on subclass, non‑inherited annotation is also returned by the current implementation
        InheritedAnno subInherited = ReflectionUtils.getClassAnnotation(SubClass.class, InheritedAnno.class);
        assertThat("SubClass should inherit InheritedAnno", subInherited, notNullValue());
        assertThat(subInherited.value(), is("super")); // value comes from SuperClass

        NonInheritedAnno subNonInherited = ReflectionUtils.getClassAnnotation(SubClass.class, NonInheritedAnno.class);
        assertThat("SubClass should also have NonInheritedAnno according to current ReflectionUtils behavior", subNonInherited, notNullValue());
        assertThat(subNonInherited.value(), is("super"));

        // No annotations on an unrelated class
        InheritedAnno unrelatedInherited = ReflectionUtils.getClassAnnotation(UnrelatedClass.class, InheritedAnno.class);
        assertThat("UnrelatedClass should have no InheritedAnno", unrelatedInherited, nullValue());

        NonInheritedAnno unrelatedNonInherited = ReflectionUtils.getClassAnnotation(UnrelatedClass.class, NonInheritedAnno.class);
        assertThat("UnrelatedClass should have no NonInheritedAnno", unrelatedNonInherited, nullValue());
    }
}
