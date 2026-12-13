package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class ReflectionUtils_getMethodAnnotation_9_SBDTest {

    // -------------------------------------------------------------------------
    // Test annotation and test hierarchy
    // -------------------------------------------------------------------------

    @Retention(RetentionPolicy.RUNTIME)
    @Target(ElementType.METHOD)
    private @interface MyAnno {
        String value();
    }

    /** Interface with an annotated method */
    private interface TestInterface {
        @MyAnno("interface")
        void ifaceMethod();
    }

    /** Super‑class with an annotated method */
    private static abstract class BaseClass implements TestInterface {
        @MyAnno("base")
        public void overriddenMethod(String arg) { }

        // inherit ifaceMethod from interface – no override here (abstract class can leave it abstract)
    }

    /** Sub‑class that overrides the method without re‑annotating */
    private static class SubClass extends BaseClass {
        @Override
        public void overriddenMethod(String arg) { }

        // also overrides the interface method without annotation
        @Override
        public void ifaceMethod() { }
    }

    @Test
    public void testGetMethodAnnotation() throws Exception {
        // -----------------------------------------------------------------
        // 1. Annotation found in superclass when the overriding method lacks it
        // -----------------------------------------------------------------
        Method overridden = SubClass.class.getMethod("overriddenMethod", String.class);
        MyAnno annoFromSuper = ReflectionUtils.getMethodAnnotation(overridden, MyAnno.class);
        assertNotNull("Annotation should be found on the superclass method", annoFromSuper);
        assertEquals("base", annoFromSuper.value());

        // -----------------------------------------------------------------
        // 2. Annotation found on an interface method when not present in class hierarchy
        // -----------------------------------------------------------------
        Method iface = SubClass.class.getMethod("ifaceMethod");
        MyAnno annoFromInterface = ReflectionUtils.getMethodAnnotation(iface, MyAnno.class);
        // The algorithm first walks the class hierarchy (SubClass → BaseClass → Object)
        // none of those declare an annotation on ifaceMethod, so it falls back to interfaces.
        assertNotNull("Annotation should be found on the interface method", annoFromInterface);
        assertEquals("interface", annoFromInterface.value());

        // -----------------------------------------------------------------
        // 3. No annotation present – should return null
        // -----------------------------------------------------------------
        Method toStringMethod = SubClass.class.getMethod("toString");
        MyAnno missing = ReflectionUtils.getMethodAnnotation(toStringMethod, MyAnno.class);
        assertNull("No annotation should be found on Object#toString", missing);

        // -----------------------------------------------------------------
        // 4. IllegalArgumentException when method argument is null
        // -----------------------------------------------------------------
        try {
            ReflectionUtils.getMethodAnnotation(null, MyAnno.class);
            fail("Expected IllegalArgumentException for null method");
        } catch (IllegalArgumentException e) {
            // expected
        }

        // -----------------------------------------------------------------
        // 5. IllegalArgumentException when annotation class argument is null
        // -----------------------------------------------------------------
        try {
            ReflectionUtils.getMethodAnnotation(overridden, null);
            fail("Expected IllegalArgumentException for null annotation class");
        } catch (IllegalArgumentException e) {
            // expected
        }

        // -----------------------------------------------------------------
        // 6. Verify caching does not affect correctness (call again)
        // -----------------------------------------------------------------
        MyAnno cachedAnno = ReflectionUtils.getMethodAnnotation(overridden, MyAnno.class);
        assertSame("Cached result should be the same instance", annoFromSuper, cachedAnno);
    }
}
