package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.annotation.*;
import java.lang.reflect.Method;

public class ReflectionUtils_getMethodAnnotation_2_SBTest {

    @Retention(RetentionPolicy.RUNTIME)
    @Target(ElementType.METHOD)
    private @interface TestAnno {
        String value() default "";
    }

    private interface UnannotatedInterface {
        void bar();
    }

    private static class SuperClass {
        @TestAnno("fromSuper")
        public void bar() {}
    }

    private static class SubClass extends SuperClass implements UnannotatedInterface {
        @Override
        public void bar() {}
    }

    private static class NoAnnoClass {
        public void baz() {}
    }

    @Test
    public void testGetMethodAnnotation() throws Exception {
        // Case 1: method overridden in subclass, annotation present on superclass
        Method overridden = SubClass.class.getMethod("bar");
        TestAnno anno = ReflectionUtils.getMethodAnnotation(overridden, TestAnno.class);
        assertNotNull("Annotation should be found on the superclass method", anno);
        assertEquals("fromSuper", anno.value());

        // Case 2: method with no annotation anywhere in the hierarchy
        Method plain = NoAnnoClass.class.getMethod("baz");
        TestAnno missing = ReflectionUtils.getMethodAnnotation(plain, TestAnno.class);
        assertNull("Annotation should be null when not present in the hierarchy", missing);
    }
}
