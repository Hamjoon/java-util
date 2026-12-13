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
public class ReflectionUtils_getClassAnnotation_8_SDTest {

    // ----- Test annotation -------------------------------------------------
    @Retention(RetentionPolicy.RUNTIME)
    @Target(ElementType.TYPE)
    public @interface MyAnno {
        String value();
    }

    // ----- Test classes / interfaces ---------------------------------------
    @MyAnno("direct")
    static class DirectAnnotatedClass { }

    @MyAnno("interface")
    interface AnnotatedInterface { }

    static class SuperClass implements AnnotatedInterface { }

    static class SubClass extends SuperClass { }

    // ----- The test ---------------------------------------------------------
    @Test
    public void testGetClassAnnotation() {
        // 1. Directly annotated class
        MyAnno direct = ReflectionUtils.getClassAnnotation(DirectAnnotatedClass.class, MyAnno.class);
        assertNotNull("Annotation should be found on directly annotated class", direct);
        assertEquals("direct", direct.value());

        // 2. Annotation inherited via interface hierarchy
        MyAnno viaInterface = ReflectionUtils.getClassAnnotation(SubClass.class, MyAnno.class);
        assertNotNull("Annotation should be found via implemented interface", viaInterface);
        assertEquals("interface", viaInterface.value());

        // 3. No annotation present anywhere
        class NoAnnoClass { }
        MyAnno missing = ReflectionUtils.getClassAnnotation(NoAnnoClass.class, MyAnno.class);
        assertNull("No annotation should be returned when none is present", missing);

        // 4. Null classToCheck should return null (no IllegalArgumentException thrown)
        MyAnno nullClassResult = ReflectionUtils.getClassAnnotation(null, MyAnno.class);
        assertNull("Null classToCheck should result in null annotation", nullClassResult);

        // 5. Null annoClass should return null (no IllegalArgumentException thrown)
        MyAnno nullAnnoResult = ReflectionUtils.getClassAnnotation(DirectAnnotatedClass.class, null);
        assertNull("Null annoClass should result in null annotation", nullAnnoResult);
    }
}
