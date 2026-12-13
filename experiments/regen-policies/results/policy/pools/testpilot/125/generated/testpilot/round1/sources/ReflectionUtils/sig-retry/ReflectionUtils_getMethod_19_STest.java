package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import java.lang.reflect.Method;
import static org.junit.Assert.*;

public class ReflectionUtils_getMethod_19_STest {

    // Simple class with overloaded methods to exercise getMethod(Object, String, int)
    static class Sample {
        public void foo() { }
        public void foo(int a) { }
        public void foo(String s, int i) { }
        private void bar() { }
    }

    @Test
    public void testGetMethod() {
        Sample sample = new Sample();

        // argCount = 0  -> should find foo()
        Method m0 = ReflectionUtils.getMethod(sample, "foo", 0);
        assertNotNull("Method with 0 args should be found", m0);
        assertEquals("Method name should be foo", "foo", m0.getName());
        assertEquals("Parameter count should be 0", 0, m0.getParameterCount());

        // argCount = 1  -> should find foo(int)
        Method m1 = ReflectionUtils.getMethod(sample, "foo", 1);
        assertNotNull("Method with 1 arg should be found", m1);
        assertEquals("Method name should be foo", "foo", m1.getName());
        assertEquals("Parameter count should be 1", 1, m1.getParameterCount());
        assertArrayEquals("Parameter type should be int", new Class[]{int.class}, m1.getParameterTypes());

        // argCount = 2  -> should find foo(String, int)
        Method m2 = ReflectionUtils.getMethod(sample, "foo", 2);
        assertNotNull("Method with 2 args should be found", m2);
        assertEquals("Method name should be foo", "foo", m2.getName());
        assertEquals("Parameter count should be 2", 2, m2.getParameterCount());
        assertArrayEquals("Parameter types should be String, int",
                new Class[]{String.class, int.class}, m2.getParameterTypes());

        // argCount = 3  -> no such method, should throw IllegalArgumentException
        try {
            ReflectionUtils.getMethod(sample, "foo", 3);
            fail("Expected IllegalArgumentException for method with 3 args");
        } catch (IllegalArgumentException expected) {
            // expected exception – test passes
        }
    }
}
