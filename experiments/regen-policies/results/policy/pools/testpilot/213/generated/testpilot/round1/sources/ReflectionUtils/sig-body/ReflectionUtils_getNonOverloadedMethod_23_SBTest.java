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
public class ReflectionUtils_getNonOverloadedMethod_23_SBTest {

    // Simple class with a single, non‑overloaded method.
    public static class Sample {
        public void foo() {}
        private void hidden() {}
    }

    // Class that deliberately overloads a method name.
    public static class Overloaded {
        public void bar() {}
        public void bar(int i) {}
    }

    @Test
    public void testGetNonOverloadedMethod() {
        // 1. Successful retrieval of a non‑overloaded public method.
        Method m = ReflectionUtils.getNonOverloadedMethod(Sample.class, "foo");
        assertNotNull("Method should not be null", m);
        assertEquals("Method name should be 'foo'", "foo", m.getName());

        // 2. Null class argument → IllegalArgumentException.
        try {
            ReflectionUtils.getNonOverloadedMethod(null, "any");
            fail("Expected IllegalArgumentException for null class");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), Matchers.containsString("null class"));
        }

        // 3. Blank method name → IllegalArgumentException.
        try {
            ReflectionUtils.getNonOverloadedMethod(Sample.class, "   ");
            fail("Expected IllegalArgumentException for blank method name");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), Matchers.containsString("null or blank method name"));
        }

        // 4. Method not present on the class → IllegalArgumentException.
        try {
            ReflectionUtils.getNonOverloadedMethod(Sample.class, "doesNotExist");
            fail("Expected IllegalArgumentException for missing method");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), Matchers.containsString("is not found on class"));
        }

        // 5. Overloaded method name → IllegalArgumentException about ambiguity.
        try {
            ReflectionUtils.getNonOverloadedMethod(Overloaded.class, "bar");
            fail("Expected IllegalArgumentException for overloaded method");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), Matchers.containsString("overloaded methods"));
        }
    }
}
