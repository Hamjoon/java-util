package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import java.lang.reflect.Constructor;
import static org.junit.Assert.assertArrayEquals;

public class ReflectionUtils_getAllConstructors_22_SDTest {

    // Sample class with a variety of constructors to verify ordering
    static class Sample {
        // public constructors
        public Sample() {}
        public Sample(int a, int b) {}

        // protected constructors
        protected Sample(String s) {}
        protected Sample(String s, int i) {}

        // package‑private (default) constructor
        Sample(double d) {}

        // private constructors
        private Sample(boolean flag) {}
        private Sample(boolean flag, String s) {}
    }

    @Test
    public void testGetAllConstructors() throws Exception {
        // Expected order: public (most params → least), protected, package‑private, private
        Constructor<?>[] expected = new Constructor<?>[] {
                Sample.class.getDeclaredConstructor(int.class, int.class), // public, 2 params
                Sample.class.getDeclaredConstructor(),                     // public, 0 params
                Sample.class.getDeclaredConstructor(String.class, int.class), // protected, 2 params
                Sample.class.getDeclaredConstructor(String.class),               // protected, 1 param
                Sample.class.getDeclaredConstructor(double.class),               // package‑private, 1 param
                Sample.class.getDeclaredConstructor(boolean.class, String.class), // private, 2 params
                Sample.class.getDeclaredConstructor(boolean.class)                // private, 1 param
        };

        Constructor<?>[] actual = ReflectionUtils.getAllConstructors(Sample.class);

        assertArrayEquals("Constructors are not ordered as expected", expected, actual);
    }
}
