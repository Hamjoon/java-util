package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;

public class ReflectionUtils_getMethod_10_SBTest {

    // Simple class with overloaded methods for testing
    public static class Sample {
        public void foo() {}
        public void foo(int a, String b) {}
        private void hidden() {}
    }

    @Test
    public void testGetMethod() {
        Sample sample = new Sample();

        // 1. Retrieve a public no‑arg method and verify its signature
        Method m0 = ReflectionUtils.getMethod(sample, "foo", 0);
        assertNotNull("Method should not be null", m0);
        assertEquals("Method name should be foo", "foo", m0.getName());
        assertEquals("Parameter count should be 0", 0, m0.getParameterCount());

        // 2. Retrieve the same method again and verify caching (same Method instance)
        Method m0Again = ReflectionUtils.getMethod(sample, "foo", 0);
        assertSame("Method instances should be identical due to caching", m0, m0Again);

        // 3. Retrieve a public method with two parameters
        Method m2 = ReflectionUtils.getMethod(sample, "foo", 2);
        assertNotNull("Method with two args should not be null", m2);
        assertEquals("Method name should be foo", "foo", m2.getName());
        assertEquals("Parameter count should be 2", 2, m2.getParameterCount());

        // 4. Verify that a null bean throws IllegalArgumentException with expected message
        try {
            ReflectionUtils.getMethod(null, "foo", 0);
            fail("Expected IllegalArgumentException for null bean");
        } catch (IllegalArgumentException e) {
            assertTrue("Exception message should mention null instance",
                    e.getMessage().contains("null instance"));
        }

        // 5. Verify that a null method name throws IllegalArgumentException with expected message
        try {
            ReflectionUtils.getMethod(sample, null, 0);
            fail("Expected IllegalArgumentException for null method name");
        } catch (IllegalArgumentException e) {
            assertTrue("Exception message should mention null method name",
                    e.getMessage().contains("null method name"));
        }

        // 6. Verify that a non‑existent method throws IllegalArgumentException with expected message
        try {
            ReflectionUtils.getMethod(sample, "doesNotExist", 0);
            fail("Expected IllegalArgumentException for missing method");
        } catch (IllegalArgumentException e) {
            assertTrue("Exception message should mention method not found",
                    e.getMessage().contains("Method: doesNotExist() is not found"));
        }
    }
}
