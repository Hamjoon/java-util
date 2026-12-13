package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import java.lang.reflect.Method;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class ReflectionUtils_getMethod_10_SBDTest {

    // Simple class with overloaded methods to exercise argCount handling
    public static class Sample {
        public void foo() { }
        public void foo(int a) { }
        public void foo(String s, int b) { }
    }

    @Test
    public void testGetMethod() {
        Sample sample = new Sample();

        // 0‑argument overload
        Method m0 = ReflectionUtils.getMethod(sample, "foo", 0);
        assertNotNull("Method with 0 args should be found", m0);
        assertEquals("Method name should be foo", "foo", m0.getName());
        assertEquals("Parameter count should be 0", 0, m0.getParameterCount());

        // Call again to verify caching (same Method instance)
        Method m0Again = ReflectionUtils.getMethod(sample, "foo", 0);
        assertSame("Cached method instance should be returned", m0, m0Again);

        // 1‑argument overload
        Method m1 = ReflectionUtils.getMethod(sample, "foo", 1);
        assertNotNull("Method with 1 arg should be found", m1);
        assertEquals("Parameter count should be 1", 1, m1.getParameterCount());

        // 2‑argument overload
        Method m2 = ReflectionUtils.getMethod(sample, "foo", 2);
        assertNotNull("Method with 2 args should be found", m2);
        assertEquals("Parameter count should be 2", 2, m2.getParameterCount());

        // IllegalArgumentException when bean is null
        try {
            ReflectionUtils.getMethod(null, "foo", 0);
            fail("Expected IllegalArgumentException for null bean");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), Matchers.containsString("null instance"));
        }

        // IllegalArgumentException when methodName is null
        try {
            ReflectionUtils.getMethod(sample, null, 0);
            fail("Expected IllegalArgumentException for null method name");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), Matchers.containsString("null method name"));
        }
    }
}
