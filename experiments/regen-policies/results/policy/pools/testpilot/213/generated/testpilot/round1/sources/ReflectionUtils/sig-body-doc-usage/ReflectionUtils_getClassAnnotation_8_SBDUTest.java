package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.annotation.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.Map;

/**
 * Tests for {@link ReflectionUtils#getClassAnnotation(Class, Class)}.
 */
public class ReflectionUtils_getClassAnnotation_8_SBDUTest {

    // ----- Test annotation -------------------------------------------------
    @Retention(RetentionPolicy.RUNTIME)
    @Target(ElementType.TYPE)
    public @interface MyAnno {
        String value() default "default";
    }

    // ----- Test hierarchy --------------------------------------------------
    @MyAnno("interface")
    public interface AnnotatedInterface {}

    @MyAnno("super")
    public static class SuperClass {}

    public static class SubClass extends SuperClass {}

    public static class ImplementsInterface implements AnnotatedInterface {}

    @Test
    public void testGetClassAnnotation() {
        // Ensure a fresh cache so the test is isolated
        Map<Object, Annotation> freshCache = new ConcurrentHashMap<>();
        ReflectionUtils.setClassAnnotationCache(freshCache);

        // 1. Direct annotation on a class
        MyAnno annoSuper = ReflectionUtils.getClassAnnotation(SuperClass.class, MyAnno.class);
        assertNotNull("Annotation should be found on SuperClass", annoSuper);
        assertEquals("super", annoSuper.value());

        // 2. Inherited annotation from superclass
        MyAnno annoSub = ReflectionUtils.getClassAnnotation(SubClass.class, MyAnno.class);
        assertNotNull("Annotation should be inherited from SuperClass", annoSub);
        assertEquals("super", annoSub.value());

        // 3. Annotation from an implemented interface
        MyAnno annoIface = ReflectionUtils.getClassAnnotation(ImplementsInterface.class, MyAnno.class);
        assertNotNull("Annotation should be found on implemented interface", annoIface);
        assertEquals("interface", annoIface.value());

        // 4. Null class argument returns null (no exception)
        assertNull("Null class argument should return null", ReflectionUtils.getClassAnnotation(null, MyAnno.class));

        // 5. Null annotation class argument throws IllegalArgumentException
        try {
            ReflectionUtils.getClassAnnotation(SuperClass.class, null);
            fail("Expected IllegalArgumentException when annoClass is null");
        } catch (IllegalArgumentException ignored) {
            // expected
        }

        // 6. Verify caching – second call returns the same instance (cached)
        MyAnno cachedAnno = ReflectionUtils.getClassAnnotation(SubClass.class, MyAnno.class);
        assertSame("Second call should return cached annotation instance", annoSub, cachedAnno);
    }
}
