package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.lang.reflect.Method;

public class ReflectionUtils_getNonOverloadedMethod_23_SBDUTest {

    // Helper classes for the test
    public static class Unique {
        public void uniqueMethod() {}
    }

    public static class Overloaded {
        public void dup() {}
        public void dup(String s) {}
    }

    public static class NoMethod {
        // intentionally empty
    }

    @Test
    public void testGetNonOverloadedMethod() {
        // ---- successful lookup of a unique, no‑arg method ----
        Method unique = ReflectionUtils.getNonOverloadedMethod(Unique.class, "uniqueMethod");
        assertNotNull("Method should be found", unique);
        assertEquals("Method name should match", "uniqueMethod", unique.getName());
        assertEquals("Method should have no parameters", 0, unique.getParameterCount());

        // ---- overloaded method should cause IllegalArgumentException ----
        try {
            ReflectionUtils.getNonOverloadedMethod(Overloaded.class, "dup");
            fail("Expected IllegalArgumentException due to overloaded methods");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(),
                    Matchers.containsString("overloaded methods"));
        }

        // ---- non‑existent method should cause IllegalArgumentException ----
        try {
            ReflectionUtils.getNonOverloadedMethod(NoMethod.class, "missing");
            fail("Expected IllegalArgumentException because method does not exist");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(),
                    Matchers.containsString("is not found on class"));
        }
    }
}
