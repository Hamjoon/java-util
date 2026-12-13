package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.lang.annotation.ElementType;
import java.lang.annotation.Annotation;
import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class ReflectionUtils_getMethodAnnotation_8_SDUTest {

    // ----- Test annotation -------------------------------------------------
    @Retention(RetentionPolicy.RUNTIME)
    @Target({ElementType.METHOD})
    public @interface MyAnno {
        String value();
    }

    // ----- Classes / interfaces used for the test -------------------------
    public static class DirectAnnotated {
        @MyAnno("direct")
        public void foo() {}
    }

    public interface BaseInterface {
        @MyAnno("interface")
        void bar(String s);
    }

    public static class SuperClass implements BaseInterface {
        // No annotation here – should inherit from the interface
        public void bar(String s) {}
    }

    public static class SubClass extends SuperClass {
        // No override – inherits the implementation from SuperClass
    }

    // ----- The single test method -----------------------------------------
    @Test
    public void testGetMethodAnnotation() throws Exception {
        // 1. Direct annotation on the method itself
        Method directMethod = DirectAnnotated.class.getMethod("foo");
        MyAnno directAnno = ReflectionUtils.getMethodAnnotation(directMethod, MyAnno.class);
        assertNotNull("Annotation should be found on directly annotated method", directAnno);
        assertEquals("direct", directAnno.value());

        // 2. Annotation inherited from an interface method
        Method inheritedMethod = SubClass.class.getMethod("bar", String.class);
        MyAnno inheritedAnno = ReflectionUtils.getMethodAnnotation(inheritedMethod, MyAnno.class);
        assertNotNull("Annotation should be found on interface method through inheritance", inheritedAnno);
        assertEquals("interface", inheritedAnno.value());

        // 3. Verify IllegalArgumentException for null method argument
        try {
            ReflectionUtils.getMethodAnnotation(null, MyAnno.class);
            fail("Expected IllegalArgumentException when method is null");
        } catch (IllegalArgumentException ignored) {
        }

        // 4. Verify IllegalArgumentException for null annotation class argument
        try {
            ReflectionUtils.getMethodAnnotation(directMethod, null);
            fail("Expected IllegalArgumentException when annotation class is null");
        } catch (IllegalArgumentException ignored) {
        }

        // 5. Simple caching sanity check – second call returns the same (or equal) result
        MyAnno secondCall = ReflectionUtils.getMethodAnnotation(directMethod, MyAnno.class);
        assertSame("Subsequent call should return the same cached annotation instance", directAnno, secondCall);
    }
}
