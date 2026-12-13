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
public class ReflectionUtils_getClassAnnotation_8_SUTest {

    @Retention(RetentionPolicy.RUNTIME)
    @Target(ElementType.TYPE)
    public @interface TestAnno {
        String value() default "default";
    }

    @TestAnno("base")
    static class BaseClass {}

    static class SubClass extends BaseClass {}

    static class Unrelated {}

    @Test
    public void testGetClassAnnotation() {
        // Directly present annotation
        TestAnno annoBase = ReflectionUtils.getClassAnnotation(BaseClass.class, TestAnno.class);
        assertNotNull("Annotation should be found on BaseClass", annoBase);
        assertEquals("base", annoBase.value());

        // Inherited from superclass (ReflectionUtils should walk the hierarchy)
        TestAnno annoSub = ReflectionUtils.getClassAnnotation(SubClass.class, TestAnno.class);
        assertNotNull("Annotation should be inherited from BaseClass", annoSub);
        assertEquals("base", annoSub.value());

        // No annotation anywhere in the hierarchy
        TestAnno annoNone = ReflectionUtils.getClassAnnotation(Unrelated.class, TestAnno.class);
        assertNull("No annotation should be found on Unrelated", annoNone);
    }
}
