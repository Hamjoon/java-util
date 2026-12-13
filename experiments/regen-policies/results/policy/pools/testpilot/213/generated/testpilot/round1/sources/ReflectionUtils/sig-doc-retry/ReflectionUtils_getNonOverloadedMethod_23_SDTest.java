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
public class ReflectionUtils_getNonOverloadedMethod_23_SDTest {

    // -------------------------------------------------------------------------
    // Test fixtures
    // -------------------------------------------------------------------------

    /** Class that contains a single no‑arg method named {@code uniqueMethod}. */
    private static class UniqueMethods {
        public void uniqueMethod() { /* no‑op */ }
        // other overloaded methods with different names – they must not interfere
        public void anotherMethod(int x) { }
    }

    /** Class that contains two no‑arg methods with the same name – overload. */
    private static class OverloadedMethods {
        public void overloaded() { }
        public void overloaded(String s) { }
    }

    /** Class that does not contain the requested method name at all. */
    private static class NoSuchMethodClass {
        public void someOtherMethod() { }
    }

    // -------------------------------------------------------------------------
    // Test
    // -------------------------------------------------------------------------

    @Test
    public void testGetNonOverloadedMethod() {
        // ---- happy path: unique, no‑arg method ----
        Method m = ReflectionUtils.getNonOverloadedMethod(UniqueMethods.class, "uniqueMethod");
        assertNotNull("Method should be found", m);
        assertEquals("Method name must match", "uniqueMethod", m.getName());
        assertEquals("Method should belong to UniqueMethods class",
                UniqueMethods.class, m.getDeclaringClass());

        // ---- error path: overloaded method name ----
        try {
            ReflectionUtils.getNonOverloadedMethod(OverloadedMethods.class, "overloaded");
            fail("Expected IllegalArgumentException for overloaded method name");
        } catch (IllegalArgumentException e) {
            // The message should indicate that the method name is ambiguous due to overloads
            assertThat(e.getMessage(), Matchers.containsString("ambiguous"));
        }

        // ---- error path: method does not exist ----
        try {
            ReflectionUtils.getNonOverloadedMethod(NoSuchMethodClass.class, "missingMethod");
            fail("Expected IllegalArgumentException for missing method");
        } catch (IllegalArgumentException e) {
            // The message should indicate that the method could not be found
            assertThat(e.getMessage(), Matchers.containsString("not found"));
        }
    }
}
