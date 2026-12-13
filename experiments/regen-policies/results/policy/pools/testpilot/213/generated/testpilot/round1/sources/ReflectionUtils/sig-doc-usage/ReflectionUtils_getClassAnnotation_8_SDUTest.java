package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.junit.Assert.assertThrows;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.lang.annotation.ElementType;

/**
 * Tests for {@link ReflectionUtils#getClassAnnotation(Class, Class)}.
 */
public class ReflectionUtils_getClassAnnotation_8_SDUTest {

    // ----- Test annotation -------------------------------------------------
    @Retention(RetentionPolicy.RUNTIME)
    @Target(ElementType.TYPE)
    public @interface TestAnno {
        String value() default "";
    }

    // ----- Test hierarchy --------------------------------------------------
    @TestAnno("base")
    public static class BaseClass { }

    public static class SubClass extends BaseClass { }

    @TestAnno("iface")
    public interface TestInterface { }

    public static class ImplClass implements TestInterface { }

    public static class NoAnnoClass { }

    // ----- The single test method -----------------------------------------
    @Test
    public void testGetClassAnnotation() {
        // 1. Annotation inherited from superclass
        TestAnno fromSuper = ReflectionUtils.getClassAnnotation(SubClass.class, TestAnno.class);
        assertNotNull("Annotation should be found on superclass", fromSuper);
        assertEquals("base", fromSuper.value());

        // 2. Annotation inherited from interface
        TestAnno fromInterface = ReflectionUtils.getClassAnnotation(ImplClass.class, TestAnno.class);
        assertNotNull("Annotation should be found on implemented interface", fromInterface);
        assertEquals("iface", fromInterface.value());

        // 3. No annotation present
        TestAnno none = ReflectionUtils.getClassAnnotation(NoAnnoClass.class, TestAnno.class);
        assertNull("No annotation should be returned as null", none);

        // 4. Caching – subsequent calls return the same cached instance
        TestAnno cachedSuper = ReflectionUtils.getClassAnnotation(SubClass.class, TestAnno.class);
        assertSame("SubClass annotation should be cached (same instance)", fromSuper, cachedSuper);

        TestAnno cachedInterface = ReflectionUtils.getClassAnnotation(ImplClass.class, TestAnno.class);
        assertSame("ImplClass annotation should be cached (same instance)", fromInterface, cachedInterface);

        // 5. Illegal arguments – null class or null annotation type
        assertThrows(IllegalArgumentException.class,
                () -> ReflectionUtils.getClassAnnotation(null, TestAnno.class));

        assertThrows(IllegalArgumentException.class,
                () -> ReflectionUtils.getClassAnnotation(SubClass.class, null));
    }
}
