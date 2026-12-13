package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;

import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class ReflectionUtils_getMethod_20_STest {

    // Sample class with overloaded methods to exercise getMethod(Object, String, int)
    private static class Sample {
        public void foo() { }
        public void foo(int a) { }
        public void foo(String s, int i) { }
        private void bar() { } // should not be found for public lookup if utility respects visibility
    }

    @Test
    public void testGetMethod() {
        Sample instance = new Sample();

        // 0‑argument overload
        Method m0 = ReflectionUtils.getMethod(instance, "foo", 0);
        assertNotNull("Method with 0 args should be found", m0);
        assertEquals("foo", m0.getName());
        assertEquals(0, m0.getParameterCount());

        // 1‑argument overload
        Method m1 = ReflectionUtils.getMethod(instance, "foo", 1);
        assertNotNull("Method with 1 arg should be found", m1);
        assertEquals("foo", m1.getName());
        assertEquals(1, m1.getParameterCount());

        // 2‑argument overload
        Method m2 = ReflectionUtils.getMethod(instance, "foo", 2);
        assertNotNull("Method with 2 args should be found", m2);
        assertEquals("foo", m2.getName());
        assertEquals(2, m2.getParameterCount());

        // Non‑existent overload – expect IllegalArgumentException
        assertThrows(
                "Method with 3 args does not exist, should throw IllegalArgumentException",
                IllegalArgumentException.class,
                () -> ReflectionUtils.getMethod(instance, "foo", 3)
        );

        // Wrong method name – also expect IllegalArgumentException
        assertThrows(
                "Non‑existing method name should throw IllegalArgumentException",
                IllegalArgumentException.class,
                () -> ReflectionUtils.getMethod(instance, "nonExisting", 0)
        );
    }
}
