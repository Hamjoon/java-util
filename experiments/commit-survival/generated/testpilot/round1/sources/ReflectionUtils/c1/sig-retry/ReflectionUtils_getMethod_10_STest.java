package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import java.lang.reflect.Method;
import static org.junit.Assert.*;

public class ReflectionUtils_getMethod_10_STest {

    // Simple bean with overloaded methods to exercise the argCount logic
    public static class SampleBean {
        public void foo() { }
        public void foo(int i) { }
        public void foo(String s, int i) { }
    }

    @Test
    public void testGetMethod() {
        SampleBean bean = new SampleBean();

        // argCount = 0  -> should return the zero‑argument foo()
        Method m0 = ReflectionUtils.getMethod(bean, "foo", 0);
        assertNotNull("Method with 0 args should be found", m0);
        assertEquals("Method name should be foo", "foo", m0.getName());
        assertEquals("Parameter count should be 0", 0, m0.getParameterCount());

        // argCount = 1  -> should return the single‑argument foo(int)
        Method m1 = ReflectionUtils.getMethod(bean, "foo", 1);
        assertNotNull("Method with 1 arg should be found", m1);
        assertEquals("Method name should be foo", "foo", m1.getName());
        assertEquals("Parameter count should be 1", 1, m1.getParameterCount());
        assertEquals("Parameter type should be int", int.class, m1.getParameterTypes()[0]);

        // argCount = 2  -> should return the two‑argument foo(String,int)
        Method m2 = ReflectionUtils.getMethod(bean, "foo", 2);
        assertNotNull("Method with 2 args should be found", m2);
        assertEquals("Method name should be foo", "foo", m2.getName());
        assertEquals("Parameter count should be 2", 2, m2.getParameterCount());
        assertEquals("First parameter type should be String", String.class, m2.getParameterTypes()[0]);
        assertEquals("Second parameter type should be int", int.class, m2.getParameterTypes()[1]);

        // Non‑existent method name should throw IllegalArgumentException
        try {
            ReflectionUtils.getMethod(bean, "nonExistent", 0);
            fail("Expected IllegalArgumentException for non‑existent method");
        } catch (IllegalArgumentException expected) {
            // expected exception
        }

        // Existing method name but wrong argCount should also throw IllegalArgumentException
        try {
            ReflectionUtils.getMethod(bean, "foo", 3);
            fail("Expected IllegalArgumentException for mismatched argCount");
        } catch (IllegalArgumentException expected) {
            // expected exception
        }
    }
}
