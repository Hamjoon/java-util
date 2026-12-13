package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;

import java.lang.reflect.Constructor;
import java.util.HashSet;
import java.util.Set;

import static org.junit.Assert.*;

public class ReflectionUtils_getAllConstructors_22_SUTest {

    // A class with constructors of every visibility and different signatures.
    static class MultiCtor {
        public MultiCtor() { }
        private MultiCtor(int i) { }
        protected MultiCtor(String s) { }
        MultiCtor(double d) { } // package‑private
    }

    @Test
    public void testGetAllConstructors() {
        Constructor<?>[] constructors = ReflectionUtils.getAllConstructors(MultiCtor.class);
        assertNotNull("Constructor array should not be null", constructors);
        assertEquals("Should discover exactly 4 constructors", 4, constructors.length);

        // Build a set of readable signatures to compare against the expected set.
        Set<String> signatures = new HashSet<>();
        for (Constructor<?> c : constructors) {
            Class<?>[] params = c.getParameterTypes();
            if (params.length == 0) {
                signatures.add("()");
            } else {
                StringBuilder sb = new StringBuilder("(");
                for (int i = 0; i < params.length; i++) {
                    if (i > 0) sb.append(",");
                    sb.append(params[i].getName());
                }
                sb.append(")");
                signatures.add(sb.toString());
            }
        }

        Set<String> expected = new HashSet<>();
        expected.add("()");                                 // public no‑arg
        expected.add("int");                               // private int
        expected.add("java.lang.String");                  // protected String
        expected.add("double");                            // package‑private double

        // Convert expected signatures to the same format used above.
        Set<String> expectedFormatted = new HashSet<>();
        expectedFormatted.add("()");
        expectedFormatted.add("(int)");
        expectedFormatted.add("(java.lang.String)");
        expectedFormatted.add("(double)");

        assertEquals("Constructor signatures should match expected ones", expectedFormatted, signatures);
    }
}
