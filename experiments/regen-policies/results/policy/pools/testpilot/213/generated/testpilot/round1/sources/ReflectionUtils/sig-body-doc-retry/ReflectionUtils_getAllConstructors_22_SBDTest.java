package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.Modifier;

import static org.junit.Assert.*;

public class ReflectionUtils_getAllConstructors_22_SBDTest {

    /**
     * Helper class that defines constructors with every visibility level.
     * Each visibility level has two constructors with different parameter counts
     * so that the ordering rules (visibility first, then descending parameter count)
     * can be verified.
     */
    static class TestClass {
        // public
        public TestClass() {}
        public TestClass(String a) {}

        // protected
        protected TestClass(String a, int b) {}
        protected TestClass(String a, int b, double c) {}

        // package‑private (default)
        TestClass(String a, int b, double c, boolean d) {}
        TestClass(String a, int b, double c, boolean d, long e) {}

        // private
        private TestClass(String a, int b, double c, boolean d, long e, float f) {}
        private TestClass(String a, int b, double c, boolean d, long e, float f, char g) {}
    }

    @Test
    public void testGetAllConstructors() throws Exception {
        // Act
        Constructor<?>[] actual = ReflectionUtils.getAllConstructors(TestClass.class);

        // Expected order:
        // 1. public constructors (most parameters first)
        // 2. protected constructors (most parameters first)
        // 3. package‑private constructors (most parameters first)
        // 4. private constructors (most parameters first)
        Constructor<?>[] expected = new Constructor<?>[] {
                // public
                TestClass.class.getDeclaredConstructor(String.class),
                TestClass.class.getDeclaredConstructor(),
                // protected
                TestClass.class.getDeclaredConstructor(String.class, int.class, double.class),
                TestClass.class.getDeclaredConstructor(String.class, int.class),
                // package‑private (default)
                TestClass.class.getDeclaredConstructor(String.class, int.class, double.class, boolean.class, long.class),
                TestClass.class.getDeclaredConstructor(String.class, int.class, double.class, boolean.class),
                // private
                TestClass.class.getDeclaredConstructor(String.class, int.class, double.class, boolean.class, long.class, float.class, char.class),
                TestClass.class.getDeclaredConstructor(String.class, int.class, double.class, boolean.class, long.class, float.class)
        };

        // Verify size
        assertEquals("Number of constructors returned", expected.length, actual.length);

        // Verify ordering and identity (use equals, not reference identity)
        for (int i = 0; i < expected.length; i++) {
            assertEquals("Constructor at index " + i + " is not in the expected order",
                    expected[i], actual[i]);
        }

        // Additional sanity checks on visibility grouping
        assertTrue(Modifier.isPublic(actual[0].getModifiers()));
        assertTrue(Modifier.isPublic(actual[1].getModifiers()));
        assertTrue(Modifier.isProtected(actual[2].getModifiers()));
        assertTrue(Modifier.isProtected(actual[3].getModifiers()));
        assertTrue(!Modifier.isPublic(actual[4].getModifiers())
                && !Modifier.isProtected(actual[4].getModifiers())
                && !Modifier.isPrivate(actual[4].getModifiers()));
        assertTrue(!Modifier.isPublic(actual[5].getModifiers())
                && !Modifier.isProtected(actual[5].getModifiers())
                && !Modifier.isPrivate(actual[5].getModifiers()));
        assertTrue(Modifier.isPrivate(actual[6].getModifiers()));
        assertTrue(Modifier.isPrivate(actual[7].getModifiers()));
    }
}
