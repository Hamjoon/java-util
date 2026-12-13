package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import java.lang.reflect.Method;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link ReflectionUtils#getNonOverloadedMethod(Class, String)}.
 */
public class ReflectionUtils_getNonOverloadedMethod_23_SDUTest {

    /** Simple class that contains a single, non‑overloaded, no‑arg method. */
    public static class Unique {
        public String uniqueMethod() {
            return "ok";
        }
    }

    /** Class that contains two methods with the same name (overloaded). */
    public static class Overloaded {
        public void overloadedMethod() { }
        public void overloadedMethod(String s) { }
    }

    @Test
    public void testGetNonOverloadedMethod() {
        // ----- happy path: a unique, no‑arg method -----
        Method unique = ReflectionUtils.getNonOverloadedMethod(Unique.class, "uniqueMethod");
        assertNotNull("Method should be found", unique);
        assertEquals("Method name must match", "uniqueMethod", unique.getName());
        assertEquals("Method must have no parameters", 0, unique.getParameterCount());
        assertEquals("Declaring class must be Unique", Unique.class, unique.getDeclaringClass());

        // ----- error path: overloaded method should cause IllegalArgumentException -----
        try {
            ReflectionUtils.getNonOverloadedMethod(Overloaded.class, "overloadedMethod");
            fail("Expected IllegalArgumentException because the method name is overloaded");
        } catch (IllegalArgumentException e) {
            // Verify that the exception message mentions the overload/ambiguity situation
            assertThat(e.getMessage(), Matchers.containsString("overloaded"));
        }
    }
}
