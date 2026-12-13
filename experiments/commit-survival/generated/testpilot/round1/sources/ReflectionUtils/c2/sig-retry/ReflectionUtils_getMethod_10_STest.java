package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;

import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class ReflectionUtils_getMethod_10_STest {

    // Simple bean with overloaded methods to exercise the argCount logic
    private static class SampleBean {
        public void foo() { }
        public void foo(int i) { }
        public void foo(String s, int i) { }
    }

    @Test
    public void testGetMethod() {
        SampleBean bean = new SampleBean();

        // 0‑argument overload
        Method m0 = ReflectionUtils.getMethod(bean.getClass(), "foo", 0);
        assertNotNull("Method with 0 arguments should be found", m0);
        assertEquals("Method name should be 'foo'", "foo", m0.getName());
        assertArrayEquals("Parameter types should be empty for 0‑arg method",
                new Class<?>[0], m0.getParameterTypes());

        // 1‑argument overload (int)
        Method m1 = ReflectionUtils.getMethod(bean.getClass(), "foo", 1);
        assertNotNull("Method with 1 argument should be found", m1);
        assertEquals("Method name should be 'foo'", "foo", m1.getName());
        assertArrayEquals("Parameter types should match int for 1‑arg method",
                new Class<?>[]{int.class}, m1.getParameterTypes());

        // 2‑argument overload (String, int)
        Method m2 = ReflectionUtils.getMethod(bean.getClass(), "foo", 2);
        assertNotNull("Method with 2 arguments should be found", m2);
        assertEquals("Method name should be 'foo'", "foo", m2.getName());
        assertArrayEquals("Parameter types should match (String, int) for 2‑arg method",
                new Class<?>[]{String.class, int.class}, m2.getParameterTypes());

        // No overload with 3 arguments – should return null
        Method m3 = ReflectionUtils.getMethod(bean.getClass(), "foo", 3);
        assertNull("Method with 3 arguments does not exist, should be null", m3);
    }
}
