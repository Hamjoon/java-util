package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import static org.junit.Assert.*;

public class ReflectionUtils_getClassAnnotation_1_SBDTest {

    // ----- Test annotation -------------------------------------------------
    @Retention(RetentionPolicy.RUNTIME)
    private @interface MyAnno { }

    // ----- Types used for the test -----------------------------------------
    @MyAnno
    private static class DirectAnnotated { }

    @MyAnno
    private static class SuperClass { }

    private static class SubClass extends SuperClass implements I2 { }

    private interface I1 { }

    @MyAnno
    private interface IAnnotated { }

    private interface I2 extends IAnnotated { }

    private static class Unrelated { }

    @Test
    public void testGetClassAnnotation() {
        // 1. Direct annotation on the class itself
        MyAnno a1 = ReflectionUtils.getClassAnnotation(DirectAnnotated.class, MyAnno.class);
        assertNotNull("Annotation should be found on DirectAnnotated", a1);
        assertEquals(MyAnno.class, a1.annotationType());

        // 2. Annotation inherited from superclass
        MyAnno a2 = ReflectionUtils.getClassAnnotation(SubClass.class, MyAnno.class);
        assertNotNull("Annotation should be found on SubClass via its superclass", a2);
        assertEquals(MyAnno.class, a2.annotationType());

        // 3. Annotation inherited from an interface (through super‑interface)
        MyAnno a3 = ReflectionUtils.getClassAnnotation(I2.class, MyAnno.class);
        assertNotNull("Annotation should be found on I2 via its super‑interface IAnnotated", a3);
        assertEquals(MyAnno.class, a3.annotationType());

        // 4. No annotation present anywhere in the hierarchy
        MyAnno a4 = ReflectionUtils.getClassAnnotation(Unrelated.class, MyAnno.class);
        assertNull("No annotation should be found for Unrelated", a4);
    }
}
