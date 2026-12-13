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
public class ReflectionUtils_getClassAnnotation_1_SDTest {

    // ----- Test annotation -------------------------------------------------
    @Retention(RetentionPolicy.RUNTIME)
    @Target(ElementType.TYPE)
    public @interface MyAnno { }

    // ----- Hierarchy for class‑level annotation -----------------------------
    @MyAnno
    public static class AnnotatedSuper { }

    public static class SubFromSuper extends AnnotatedSuper { }

    // ----- Hierarchy for interface‑level annotation -------------------------
    @MyAnno
    public interface AnnotatedInterface { }

    public interface ChildInterface extends AnnotatedInterface { }

    public static class ImplFromInterface implements ChildInterface { }

    // ----- Class without any annotation ------------------------------------
    public static class NoAnnotation { }

    @Test
    public void testGetClassAnnotation() {
        // 1. Annotation present on a direct superclass
        MyAnno annoFromSuper = ReflectionUtils.getClassAnnotation(SubFromSuper.class, MyAnno.class);
        assertNotNull("Annotation should be found on superclass", annoFromSuper);

        // 2. Annotation present on a super‑interface (via implemented interface hierarchy)
        MyAnno annoFromInterface = ReflectionUtils.getClassAnnotation(ImplFromInterface.class, MyAnno.class);
        assertNotNull("Annotation should be found on super‑interface", annoFromInterface);

        // 3. Annotation not present anywhere in the hierarchy
        MyAnno annoMissing = ReflectionUtils.getClassAnnotation(NoAnnotation.class, MyAnno.class);
        assertNull("No annotation should be found", annoMissing);
    }
}
