package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;

public class ReflectionUtils_getNonOverloadedMethod_12_SBTest {

    // Simple class with a single, non‑overloaded public method
    static class SampleClass {
        public void sample() {}
        private void hidden() {}
    }

    @Test
    public void testGetNonOverloadedMethod() {
        // 1. Successful lookup of a non‑overloaded method
        Method method = ReflectionUtils.getNonOverloadedMethod(SampleClass.class, "sample");
        assertNotNull("Method should not be null", method);
        assertEquals("Method name should be 'sample'", "sample", method.getName());
        assertEquals("Declaring class should be SampleClass", SampleClass.class, method.getDeclaringClass());

        // 2. Null class argument should throw IllegalArgumentException
        try {
            ReflectionUtils.getNonOverloadedMethod(null, "sample");
            fail("Expected IllegalArgumentException for null class");
        } catch (IllegalArgumentException e) {
            assertTrue("Exception message should mention null class",
                    e.getMessage().contains("null class"));
        }

        // 3. Null method name argument should throw IllegalArgumentException
        try {
            ReflectionUtils.getNonOverloadedMethod(SampleClass.class, null);
            fail("Expected IllegalArgumentException for null method name");
        } catch (IllegalArgumentException e) {
            assertTrue("Exception message should mention null method name",
                    e.getMessage().contains("null method name"));
        }

        // 4. Non‑existent method should throw IllegalArgumentException
        try {
            ReflectionUtils.getNonOverloadedMethod(SampleClass.class, "doesNotExist");
            fail("Expected IllegalArgumentException for missing method");
        } catch (IllegalArgumentException e) {
            assertTrue("Exception message should indicate method not found",
                    e.getMessage().contains("is not found"));
        }
    }
}
