package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.lang.annotation.ElementType;

public class ReflectionUtils_getClassAnnotation_7_SDTest {

    // ----- Test annotation -------------------------------------------------
    @Retention(RetentionPolicy.RUNTIME)
    @Target(ElementType.TYPE)
    public @interface MyAnno {
        String value();
    }

    // ----- Classes / interfaces used in the test ---------------------------
    @MyAnno("direct")
    static class DirectAnnotatedClass {}

    @MyAnno("super")
    static class SuperClass {}

    // SubClass extends SuperClass and also implements an annotated interface.
    static class SubClass extends SuperClass implements AnnotatedInterface {}

    @MyAnno("iface")
    static interface AnnotatedInterface {}

    static class InterfaceImpl implements AnnotatedInterface {}

    static class NoAnnotationClass {}

    @Test
    public void testGetClassAnnotation() {
        // 1. Direct annotation on the class
        MyAnno direct = ReflectionUtils.getClassAnnotation(DirectAnnotatedClass.class, MyAnno.class);
        assertNotNull("Annotation should be found on the class itself", direct);
        assertEquals("direct", direct.value());

        // 2. Annotation inherited from an implemented interface (takes precedence over superclass)
        MyAnno fromInterfaceOnSub = ReflectionUtils.getClassAnnotation(SubClass.class, MyAnno.class);
        assertNotNull("Annotation should be found on the implemented interface", fromInterfaceOnSub);
        assertEquals("iface", fromInterfaceOnSub.value());

        // 3. Annotation found on an implemented interface (different class)
        MyAnno fromInterface = ReflectionUtils.getClassAnnotation(InterfaceImpl.class, MyAnno.class);
        assertNotNull("Annotation should be found on the implemented interface", fromInterface);
        assertEquals("iface", fromInterface.value());

        // 4. No annotation present anywhere in the hierarchy
        MyAnno none = ReflectionUtils.getClassAnnotation(NoAnnotationClass.class, MyAnno.class);
        assertNull("No annotation should be returned when none is present", none);

        // 5. IllegalArgumentException for null arguments
        try {
            ReflectionUtils.getClassAnnotation(null, MyAnno.class);
            fail("Expected IllegalArgumentException for null classToCheck");
        } catch (IllegalArgumentException ignored) { }

        try {
            ReflectionUtils.getClassAnnotation(NoAnnotationClass.class, null);
            fail("Expected IllegalArgumentException for null annoClass");
        } catch (IllegalArgumentException ignored) { }
    }
}
