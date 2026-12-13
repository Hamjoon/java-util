package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Annotation;
import java.lang.reflect.Method;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ReflectionUtils_getMethodAnnotation_2_SBTest {

    // ----- Test annotation -------------------------------------------------
    @Retention(RetentionPolicy.RUNTIME)
    public @interface MyAnno {
        String value();
    }

    // ----- Interface with annotated method ---------------------------------
    public interface IAnnotated {
        @MyAnno("interface")
        void foo();
    }

    // ----- Superclass with annotated method ---------------------------------
    public static class SuperAnnotated {
        @MyAnno("super")
        public void bar() { }
    }

    // ----- Subclass that implements the interface and extends the superclass ---
    public static class Sub extends SuperAnnotated implements IAnnotated {
        // No annotation on this override – we rely on inheritance/interface lookup
        @Override
        public void foo() { }

        // No override for bar(); inherits directly from SuperAnnotated
        public void baz() { }
    }

    @Test
    public void testGetMethodAnnotation() throws Exception {
        // 1. Annotation inherited from interface
        Method fooMethod = Sub.class.getMethod("foo");
        MyAnno fooAnno = ReflectionUtils.getMethodAnnotation(fooMethod, MyAnno.class);
        assertNotNull("Annotation from interface should be found", fooAnno);
        assertThat(fooAnno.value(), is("interface"));

        // 2. Annotation inherited from superclass
        Method barMethod = Sub.class.getMethod("bar");
        MyAnno barAnno = ReflectionUtils.getMethodAnnotation(barMethod, MyAnno.class);
        assertNotNull("Annotation from superclass should be found", barAnno);
        assertThat(barAnno.value(), is("super"));

        // 3. No annotation present anywhere
        Method bazMethod = Sub.class.getMethod("baz");
        MyAnno bazAnno = ReflectionUtils.getMethodAnnotation(bazMethod, MyAnno.class);
        assertNull("No annotation should be found for method without any", bazAnno);
    }
}
