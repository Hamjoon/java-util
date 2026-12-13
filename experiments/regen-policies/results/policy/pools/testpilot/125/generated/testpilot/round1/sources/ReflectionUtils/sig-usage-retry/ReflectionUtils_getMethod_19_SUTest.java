package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;

import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class ReflectionUtils_getMethod_19_SUTest {

    // Simple class with overloaded methods to exercise getMethod(Object, String, int)
    static class Sample {
        public void foo() { }
        public void foo(String s) { }
        public void foo(String s, int i) { }
        private void bar(int i) { }
    }

    @Test
    public void testGetMethod() {
        Sample sample = new Sample();

        // argCount = 0  -> should retrieve the no‑arg foo()
        Method m0 = ReflectionUtils.getMethod(sample, "foo", 0);
        assertNotNull("Method with 0 args should be found", m0);
        assertEquals("foo", m0.getName());
        assertEquals(0, m0.getParameterCount());

        // argCount = 1  -> should retrieve foo(String)
        Method m1 = ReflectionUtils.getMethod(sample, "foo", 1);
        assertNotNull("Method with 1 arg should be found", m1);
        assertEquals("foo", m1.getName());
        assertEquals(1, m1.getParameterCount());
        assertEquals(String.class, m1.getParameterTypes()[0]);

        // argCount = 2  -> should retrieve foo(String, int)
        Method m2 = ReflectionUtils.getMethod(sample, "foo", 2);
        assertNotNull("Method with 2 args should be found", m2);
        assertEquals("foo", m2.getName());
        assertEquals(2, m2.getParameterCount());
        assertEquals(String.class, m2.getParameterTypes()[0]);
        assertEquals(int.class, m2.getParameterTypes()[1]);

        // argCount that does not exist should throw IllegalArgumentException
        try {
            ReflectionUtils.getMethod(sample, "foo", 3);
            fail("Expected IllegalArgumentException for non‑existent method with 3 args");
        } catch (IllegalArgumentException expected) {
            // expected path – test passes
        }

        // Verify that a private method is also discoverable when argCount matches
        Method privateBar = ReflectionUtils.getMethod(sample, "bar", 1);
        assertNotNull("Private method with 1 arg should be found", privateBar);
        assertEquals("bar", privateBar.getName());
        assertEquals(1, privateBar.getParameterCount());
    }
}
