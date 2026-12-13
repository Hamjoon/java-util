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
public class ReflectionUtils_getNonOverloadedMethod_22_SUTest {

    /** Simple class used for the tests. */
    public static class Sample {
        public void uniqueMethod() { /* no‑op */ }

        public void overloadedMethod() { /* no‑op */ }

        public void overloadedMethod(int i) { /* no‑op */ }
    }

    @Test
    public void testGetNonOverloadedMethod() {
        // ---- happy path: a method that is not overloaded ----
        Method unique = ReflectionUtils.getNonOverloadedMethod(Sample.class, "uniqueMethod");
        assertNotNull("Method should be found", unique);
        assertEquals("Method name must match", "uniqueMethod", unique.getName());
        assertEquals("uniqueMethod should have no parameters", 0, unique.getParameterCount());

        // ---- error path: method name that is overloaded ----
        try {
            ReflectionUtils.getNonOverloadedMethod(Sample.class, "overloadedMethod");
            fail("Expected IllegalArgumentException because 'overloadedMethod' is overloaded");
        } catch (IllegalArgumentException e) {
            // Verify that the exception message mentions the method name (implementation detail may vary)
            assertThat(e.getMessage(), Matchers.containsString("overloadedMethod"));
        }
    }
}
