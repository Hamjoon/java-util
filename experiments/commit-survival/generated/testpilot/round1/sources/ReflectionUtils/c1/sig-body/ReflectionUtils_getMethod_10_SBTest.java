package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;

/**
 * Tests for {@link ReflectionUtils#getMethod(Object, String, int)}.
 * The single test method exercises normal lookup, caching, and the three
 * error conditions (null bean, null method name, method not found).
 */
public class ReflectionUtils_getMethod_10_SBTest {

    // Simple class with a few methods to be reflected upon.
    public static class SampleClass {
        public void noArgs() { }
        public String withArgs(int a, String b) { return b + a; }
        private void privateMethod() { }
    }

    @Test
    public void testGetMethod() {
        SampleClass bean = new SampleClass();

        // ----- Normal lookup: no‑arg method -----
        Method m1 = ReflectionUtils.getMethod(bean, "noArgs", 0);
        assertNotNull("Method should not be null", m1);
        assertEquals("Method name mismatch", "noArgs", m1.getName());
        assertEquals("Parameter count mismatch", 0, m1.getParameterCount());

        // ----- Normal lookup: two‑arg method -----
        Method m2 = ReflectionUtils.getMethod(bean, "withArgs", 2);
        assertNotNull("Method should not be null", m2);
        assertEquals("Method name mismatch", "withArgs", m2.getName());
        assertEquals("Parameter count mismatch", 2, m2.getParameterCount());

        // ----- Caching: subsequent calls return the same Method instance -----
        Method m1Again = ReflectionUtils.getMethod(bean, "noArgs", 0);
        Method m2Again = ReflectionUtils.getMethod(bean, "withArgs", 2);
        assertSame("Cached method instance should be identical (noArgs)", m1, m1Again);
        assertSame("Cached method instance should be identical (withArgs)", m2, m2Again);

        // ----- Null bean -> IllegalArgumentException with expected message -----
        try {
            ReflectionUtils.getMethod(null, "noArgs", 0);
            fail("Expected IllegalArgumentException for null bean");
        } catch (IllegalArgumentException e) {
            assertTrue("Exception message should mention null instance",
                    e.getMessage().contains("null instance"));
        }

        // ----- Null method name -> IllegalArgumentException with expected message -----
        try {
            ReflectionUtils.getMethod(bean, null, 0);
            fail("Expected IllegalArgumentException for null method name");
        } catch (IllegalArgumentException e) {
            assertTrue("Exception message should mention null method name",
                    e.getMessage().contains("null method name"));
        }

        // ----- Method not found -> IllegalArgumentException with expected message -----
        try {
            ReflectionUtils.getMethod(bean, "doesNotExist", 0);
            fail("Expected IllegalArgumentException for missing method");
        } catch (IllegalArgumentException e) {
            assertTrue("Exception message should mention method is not found",
                    e.getMessage().contains("is not found"));
        }
    }
}
