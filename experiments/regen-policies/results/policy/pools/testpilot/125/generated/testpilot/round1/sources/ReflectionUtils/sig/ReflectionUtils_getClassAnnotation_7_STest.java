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
public class ReflectionUtils_getClassAnnotation_7_STest {

    // Simple runtime annotation for testing
    @Retention(RetentionPolicy.RUNTIME)
    @Target(ElementType.TYPE)
    public @interface TestAnno {
        String value() default "";
    }

    // Base class annotated with @TestAnno
    @TestAnno("base")
    public static class BaseClass {
    }

    // Subclass does NOT declare the annotation itself
    public static class SubClass extends BaseClass {
    }

    // Unrelated class without any annotation
    public static class NoAnnoClass {
    }

    @Test
    public void testGetClassAnnotation() {
        // Direct annotation on the class
        TestAnno direct = ReflectionUtils.getClassAnnotation(BaseClass.class, TestAnno.class);
        assertNotNull("Annotation should be found on BaseClass", direct);
        assertEquals("base", direct.value());

        // Inherited annotation: SubClass should inherit the annotation from BaseClass
        TestAnno inherited = ReflectionUtils.getClassAnnotation(SubClass.class, TestAnno.class);
        assertNotNull("Annotation should be inherited from BaseClass to SubClass", inherited);
        assertEquals("base", inherited.value());

        // No annotation present: should return null
        TestAnno missing = ReflectionUtils.getClassAnnotation(NoAnnoClass.class, TestAnno.class);
        assertNull("No annotation should be found on NoAnnoClass", missing);
    }
}
