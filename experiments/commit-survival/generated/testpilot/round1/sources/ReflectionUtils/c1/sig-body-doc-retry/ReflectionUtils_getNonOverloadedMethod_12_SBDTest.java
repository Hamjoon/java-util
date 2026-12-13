package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import java.lang.reflect.Method;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.containsString;

public class ReflectionUtils_getNonOverloadedMethod_12_SBDTest {

    // Simple class used for reflection tests
    private static class TestClass {
        public void uniqueMethod() { /* no‑op */ }
        // Overloaded name – should cause an exception when queried via getNonOverloadedMethod
        public void overloadedMethod() { /* no‑op */ }
        public void overloadedMethod(String s) { /* no‑op */ }
    }

    @Test
    public void testGetNonOverloadedMethod() {
        // 1. Normal case – method exists and is not overloaded
        Method m = ReflectionUtils.getNonOverloadedMethod(TestClass.class, "uniqueMethod");
        assertNotNull("Method should not be null", m);
        assertEquals("Method name should match", "uniqueMethod", m.getName());
        assertEquals("Declaring class should be TestClass", TestClass.class, m.getDeclaringClass());

        // 2. Null class argument – expect IllegalArgumentException
        try {
            ReflectionUtils.getNonOverloadedMethod(null, "anyMethod");
            fail("Expected IllegalArgumentException for null class");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), containsString("null class"));
        }

        // 3. Null method name – expect IllegalArgumentException
        try {
            ReflectionUtils.getNonOverloadedMethod(TestClass.class, null);
            fail("Expected IllegalArgumentException for null method name");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), containsString("null method name"));
        }

        // 4. Method not present – expect IllegalArgumentException
        try {
            ReflectionUtils.getNonOverloadedMethod(TestClass.class, "nonExistent");
            fail("Expected IllegalArgumentException for missing method");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), containsString("is not found"));
        }

        // 5. Overloaded name – should throw IllegalArgumentException because the method name is ambiguous
        try {
            ReflectionUtils.getNonOverloadedMethod(TestClass.class, "overloadedMethod");
            fail("Expected IllegalArgumentException for overloaded method name");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), containsString("overloaded methods"));
        }
    }
}
