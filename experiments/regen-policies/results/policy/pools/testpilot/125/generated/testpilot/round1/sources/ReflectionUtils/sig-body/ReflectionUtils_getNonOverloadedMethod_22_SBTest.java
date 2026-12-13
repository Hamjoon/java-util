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
public class ReflectionUtils_getNonOverloadedMethod_22_SBTest {

    // Simple class with a single, non‑overloaded method
    public static class Simple {
        public void uniqueMethod() {}
    }

    // Class that defines an overloaded method name
    public static class Overloaded {
        public void overloadedMethod() {}
        public void overloadedMethod(String s) {}
    }

    // Class that does not define the requested method
    public static class NoSuchMethod {
        public void someOtherMethod() {}
    }

    @Test
    public void testGetNonOverloadedMethod() {
        // 1. Successful retrieval of a non‑overloaded method
        Method m1 = ReflectionUtils.getNonOverloadedMethod(Simple.class, "uniqueMethod");
        assertNotNull("Method should be found", m1);
        assertEquals("Method name should match", "uniqueMethod", m1.getName());
        assertEquals("Declaring class should be Simple", Simple.class, m1.getDeclaringClass());

        // 2. Attempt to retrieve an overloaded method – expect IllegalArgumentException
        try {
            ReflectionUtils.getNonOverloadedMethod(Overloaded.class, "overloadedMethod");
            fail("Expected IllegalArgumentException for overloaded method");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(),
                    Matchers.containsString("overloaded methods"));
        }

        // 3. Attempt to retrieve a non‑existent method – expect IllegalArgumentException
        try {
            ReflectionUtils.getNonOverloadedMethod(NoSuchMethod.class, "missingMethod");
            fail("Expected IllegalArgumentException for missing method");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(),
                    Matchers.allOf(
                            Matchers.containsString("missingMethod"),
                            Matchers.containsString("is not found")));
        }
    }
}
