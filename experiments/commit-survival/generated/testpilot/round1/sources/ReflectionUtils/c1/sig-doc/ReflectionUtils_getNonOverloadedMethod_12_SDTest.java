package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.lang.reflect.Method;

/**
 * Tests for {@link ReflectionUtils#getNonOverloadedMethod(Class, String)}.
 */
public class ReflectionUtils_getNonOverloadedMethod_12_SDTest {

    // ----------------------------------------------------------------------
    // Helper classes used by the test
    // ----------------------------------------------------------------------
    /** Simple class with a single, non‑overloaded method. */
    public static class SingleMethod {
        public void uniqueMethod() { /* no‑op */ }
    }

    /** Class that deliberately overloads a method name. */
    public static class OverloadedMethod {
        public void dup() { /* no‑op */ }
        public void dup(String s) { /* no‑op */ }
    }

    /** Class that does not contain the requested method. */
    public static class NoSuchMethod { }

    // ----------------------------------------------------------------------
    // Test
    // ----------------------------------------------------------------------
    @Test
    public void testGetNonOverloadedMethod() {
        // 1. Successful lookup of a non‑overloaded method
        Method m = ReflectionUtils.getNonOverloadedMethod(SingleMethod.class, "uniqueMethod");
        assertNotNull("Method should be found", m);
        assertEquals("Method name should match", "uniqueMethod", m.getName());
        assertEquals("Declaring class should be SingleMethod", SingleMethod.class, m.getDeclaringClass());

        // 2. Attempt to retrieve an overloaded method – should throw IllegalArgumentException
        try {
            ReflectionUtils.getNonOverloadedMethod(OverloadedMethod.class, "dup");
            fail("Expected IllegalArgumentException for overloaded method name");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), Matchers.containsString("overloaded"));
        }

        // 3. Attempt to retrieve a non‑existent method – should also throw IllegalArgumentException
        try {
            ReflectionUtils.getNonOverloadedMethod(NoSuchMethod.class, "missing");
            fail("Expected IllegalArgumentException for missing method");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), Matchers.containsString("not found"));
        }
    }
}
