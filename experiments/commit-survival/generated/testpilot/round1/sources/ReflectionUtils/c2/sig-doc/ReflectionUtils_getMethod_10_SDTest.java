package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;

import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class ReflectionUtils_getMethod_10_SDTest {

    // Sample class with overloaded methods to exercise argCount handling
    static class Sample {
        public void foo() {}
        public void foo(String s) {}
        public void foo(String s, int i) {}
        private void hidden() {}
    }

    @Test
    public void testGetMethod() {
        Sample obj = new Sample();

        // argCount = 0 → should retrieve the zero‑argument foo()
        Method m0 = ReflectionUtils.getMethod(obj, "foo", 0);
        assertNotNull("Method with 0 args should not be null", m0);
        assertEquals("Method should have 0 parameters", 0, m0.getParameterTypes().length);

        // Verify caching – the same Method instance should be returned on a second call
        Method m0Again = ReflectionUtils.getMethod(obj, "foo", 0);
        assertSame("Cached method instance should be returned", m0, m0Again);

        // argCount = 1 → should retrieve foo(String)
        Method m1 = ReflectionUtils.getMethod(obj, "foo", 1);
        assertNotNull("Method with 1 arg should not be null", m1);
        assertEquals("Method should have 1 parameter", 1, m1.getParameterTypes().length);
        assertEquals("Parameter type should be String", String.class, m1.getParameterTypes()[0]);

        // argCount = 2 → should retrieve foo(String, int)
        Method m2 = ReflectionUtils.getMethod(obj, "foo", 2);
        assertNotNull("Method with 2 args should not be null", m2);
        assertEquals("Method should have 2 parameters", 2, m2.getParameterTypes().length);
        assertArrayEquals("Parameter types should match",
                new Class[]{String.class, int.class},
                m2.getParameterTypes());

        // argCount that does not match any overload → IllegalArgumentException
        try {
            ReflectionUtils.getMethod(obj, "foo", 3);
            fail("Expected IllegalArgumentException for argCount 3");
        } catch (IllegalArgumentException expected) {
            // expected path
        }

        // Unknown method name → IllegalArgumentException
        try {
            ReflectionUtils.getMethod(obj, "bar", 0);
            fail("Expected IllegalArgumentException for unknown method name");
        } catch (IllegalArgumentException expected) {
            // expected path
        }

        // Null bean → IllegalArgumentException
        try {
            ReflectionUtils.getMethod(null, "foo", 0);
            fail("Expected IllegalArgumentException for null bean");
        } catch (IllegalArgumentException expected) {
            // expected path
        }
    }
}
