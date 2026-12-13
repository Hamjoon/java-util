package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;

import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class ReflectionUtils_getMethod_10_SDTest {

    // Simple class with overloaded methods to exercise argCount handling.
    private static class Sample {
        public void foo() { }
        public void foo(int a) { }
        public void foo(String s, int b) { }
    }

    @Test
    public void testGetMethod() {
        Sample sample = new Sample();

        // argCount = 0  → should retrieve the no‑arg foo()
        Method m0 = ReflectionUtils.getMethod(sample, "foo", 0);
        assertNotNull("Method with 0 args should not be null", m0);
        assertEquals("Method name should be foo", "foo", m0.getName());
        assertEquals("Parameter count should be 0", 0, m0.getParameterCount());

        // Call again to verify caching (same Method instance returned)
        Method m0Again = ReflectionUtils.getMethod(sample, "foo", 0);
        assertSame("Cached method instance should be returned", m0, m0Again);

        // argCount = 1  → should retrieve the foo(int) overload
        Method m1 = ReflectionUtils.getMethod(sample, "foo", 1);
        assertNotNull("Method with 1 arg should not be null", m1);
        assertEquals("Parameter count should be 1", 1, m1.getParameterCount());
        assertEquals("Parameter type should be int", int.class, m1.getParameterTypes()[0]);

        // argCount = 2  → should retrieve the foo(String,int) overload
        Method m2 = ReflectionUtils.getMethod(sample, "foo", 2);
        assertNotNull("Method with 2 args should not be null", m2);
        assertEquals("Parameter count should be 2", 2, m2.getParameterCount());
        assertArrayEquals("Parameter types should match",
                new Class[]{String.class, int.class},
                m2.getParameterTypes());

        // argCount that does not match any overload should throw IllegalArgumentException
        try {
            ReflectionUtils.getMethod(sample, "foo", 3);
            fail("Expected IllegalArgumentException for non‑existent overload with argCount 3");
        } catch (IllegalArgumentException expected) {
            // expected path
        }

        // Null bean should also result in IllegalArgumentException
        try {
            ReflectionUtils.getMethod(null, "foo", 0);
            fail("Expected IllegalArgumentException for null bean");
        } catch (IllegalArgumentException expected) {
            // expected path
        }
    }
}
