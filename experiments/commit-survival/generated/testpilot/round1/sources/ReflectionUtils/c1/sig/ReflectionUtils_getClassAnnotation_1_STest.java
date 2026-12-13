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
public class ReflectionUtils_getClassAnnotation_1_STest {

    // ----- Test annotation -------------------------------------------------
    @Retention(RetentionPolicy.RUNTIME)
    @Target(ElementType.TYPE)
    public @interface TestAnno {
        String value() default "";
    }

    // ----- Classes used in the test ----------------------------------------
    @TestAnno("base")
    public static class BaseClass { }

    public static class SubClass extends BaseClass { }

    public static class NoAnnoClass { }

    // ----- The single test method -------------------------------------------
    @Test
    public void testGetClassAnnotation() {
        // Annotation should be found on a superclass
        TestAnno annoFromSub = ReflectionUtils.getClassAnnotation(SubClass.class, TestAnno.class);
        assertNotNull("Annotation should be inherited from BaseClass", annoFromSub);
        assertEquals("base", annoFromSub.value());

        // Annotation should be null when not present anywhere in the hierarchy
        TestAnno annoFromNoAnno = ReflectionUtils.getClassAnnotation(NoAnnoClass.class, TestAnno.class);
        assertNull("No annotation should be found on a class without it", annoFromNoAnno);
    }
}
