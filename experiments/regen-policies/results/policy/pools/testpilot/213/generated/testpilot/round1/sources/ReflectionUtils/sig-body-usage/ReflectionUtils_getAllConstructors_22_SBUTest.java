package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import java.lang.reflect.Constructor;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.Assert.*;

public class ReflectionUtils_getAllConstructors_22_SBUTest {

    // A test class with a variety of constructors (public, protected, package‑private, private)
    static class TestClass {
        public TestClass() { }
        protected TestClass(String s, int i) { }
        TestClass(double d) { }               // package‑private
        private TestClass(int i) { }
    }

    @Test
    public void testGetAllConstructors() {
        // ----- normal class -------------------------------------------------
        Constructor<?>[] constructors = ReflectionUtils.getAllConstructors(TestClass.class);
        assertNotNull("Result should never be null", constructors);
        // Expect exactly the four constructors declared above
        assertEquals("Unexpected number of constructors returned", 4, constructors.length);

        // Build a set of the parameter type lists we expect
        Set<List<Class<?>>> expected = new HashSet<>();
        expected.add(Arrays.asList());                                 // public TestClass()
        expected.add(Arrays.asList(String.class, int.class));          // protected TestClass(String,int)
        expected.add(Arrays.asList(double.class));                     // package‑private TestClass(double)
        expected.add(Arrays.asList(int.class));                        // private TestClass(int)

        // Verify each returned constructor matches one of the expected signatures
        for (Constructor<?> ctor : constructors) {
            List<Class<?>> actual = Arrays.asList(ctor.getParameterTypes());
            assertTrue("Unexpected constructor signature: " + actual, expected.remove(actual));
        }
        // After removing all matches the expected set should be empty
        assertTrue("Some expected constructors were not found: " + expected, expected.isEmpty());

        // ----- null argument ------------------------------------------------
        Constructor<?>[] nullResult = ReflectionUtils.getAllConstructors(null);
        assertNotNull("Null input should yield a non‑null array", nullResult);
        assertEquals("Null input should yield an empty array", 0, nullResult.length);
    }
}
