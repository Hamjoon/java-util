package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;

import java.lang.reflect.Constructor;

import static org.junit.Assert.assertArrayEquals;

/**
 * Tests for {@link ReflectionUtils#getAllConstructors(Class)}.
 */
public class ReflectionUtils_getAllConstructors_22_SDUTest {

    // A class with a variety of constructors to exercise the ordering rules.
    static class TestClass {
        // public
        public TestClass() {}
        public TestClass(int a, int b) {}

        // protected
        protected TestClass(String s) {}
        protected TestClass(String s, int i) {}

        // package‑private (default)
        TestClass(double d) {}
        TestClass(double d, double e, double f) {}

        // private
        private TestClass(boolean b) {}
        private TestClass(boolean b, char c) {}
    }

    @Test
    public void testGetAllConstructors() throws Exception {
        // Obtain the constructors via the utility method.
        Constructor<?>[] actual = ReflectionUtils.getAllConstructors(TestClass.class);

        // Build the expected ordering: visibility (public → protected → package → private)
        // and, within each visibility level, descending parameter count.
        Constructor<?>[] expected = new Constructor[]{
                // public
                TestClass.class.getDeclaredConstructor(int.class, int.class),
                TestClass.class.getDeclaredConstructor(),
                // protected
                TestClass.class.getDeclaredConstructor(String.class, int.class),
                TestClass.class.getDeclaredConstructor(String.class),
                // package‑private (default)
                TestClass.class.getDeclaredConstructor(double.class, double.class, double.class),
                TestClass.class.getDeclaredConstructor(double.class),
                // private
                TestClass.class.getDeclaredConstructor(boolean.class, char.class),
                TestClass.class.getDeclaredConstructor(boolean.class)
        };

        assertArrayEquals("Constructors should be ordered by visibility and parameter count",
                expected, actual);
    }
}
