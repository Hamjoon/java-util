package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;

/**
 * Tests for {@link ReflectionUtils#getNonOverloadedMethod(Class, String)}.
 */
public class ReflectionUtils_getNonOverloadedMethod_22_SBDTest {

    // Simple class with a single, non‑overloaded no‑arg method.
    public static class Simple {
        public String greet() { return "hello"; }
    }

    // Class that defines two methods with the same name (overloaded).
    public static class Overloaded {
        public void greet() {}
        public void greet(String name) {}
    }

    @Test
    public void testGetNonOverloadedMethod() {
        // ---- happy path: method exists and is not overloaded ----
        Method m = ReflectionUtils.getNonOverloadedMethod(Simple.class, "greet");
        assertNotNull("Method should be found", m);
        assertEquals("Method name must match", "greet", m.getName());
        assertEquals("Declaring class must be Simple", Simple.class, m.getDeclaringClass());

        // ---- error path: overloaded method should cause IllegalArgumentException ----
        try {
            ReflectionUtils.getNonOverloadedMethod(Overloaded.class, "greet");
            fail("Expected IllegalArgumentException due to overloaded method");
        } catch (IllegalArgumentException e) {
            // Verify that the exception message mentions overload ambiguity.
            assertTrue("Exception message should mention overloaded methods",
                    e.getMessage().contains("overloaded methods"));
        }

        // ---- error path: method does not exist ----
        try {
            ReflectionUtils.getNonOverloadedMethod(Simple.class, "nonexistent");
            fail("Expected IllegalArgumentException for missing method");
        } catch (IllegalArgumentException e) {
            assertTrue("Exception message should mention method not found",
                    e.getMessage().contains("is not found"));
        }
    }
}
