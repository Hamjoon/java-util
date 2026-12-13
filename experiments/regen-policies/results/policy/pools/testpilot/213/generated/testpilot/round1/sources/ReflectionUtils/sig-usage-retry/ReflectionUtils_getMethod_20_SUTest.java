package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;

import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class ReflectionUtils_getMethod_20_SUTest {

    // Simple class with overloaded and non‑public methods for the test
    static class Sample {
        public String foo() { return "zero"; }
        public String foo(String s) { return "one:" + s; }
        private int bar(int a, int b) { return a + b; }
        protected void baz() { /* no‑op */ }
    }

    @Test
    public void testGetMethod() {
        Sample instance = new Sample();

        // 0‑arg overload of foo()
        Method mZero = ReflectionUtils.getMethod(instance, "foo", 0);
        assertNotNull("Method foo() with 0 args should be found", mZero);
        assertEquals("Method name should be foo", "foo", mZero.getName());
        assertEquals("Parameter count should be 0", 0, mZero.getParameterCount());
        assertEquals("Declaring class should be Sample", Sample.class, mZero.getDeclaringClass());

        // 1‑arg overload of foo(String)
        Method mOne = ReflectionUtils.getMethod(instance, "foo", 1);
        assertNotNull("Method foo(String) with 1 arg should be found", mOne);
        assertEquals("Method name should be foo", "foo", mOne.getName());
        assertEquals("Parameter count should be 1", 1, mOne.getParameterCount());
        assertEquals("Parameter type should be String", String.class, mOne.getParameterTypes()[0]);

        // Private method bar(int,int) – should still be located
        Method mBar = ReflectionUtils.getMethod(instance, "bar", 2);
        assertNotNull("Private method bar(int,int) with 2 args should be found", mBar);
        assertEquals("Method name should be bar", "bar", mBar.getName());
        assertEquals("Parameter count should be 2", 2, mBar.getParameterCount());
        assertEquals("First parameter type should be int", int.class, mBar.getParameterTypes()[0]);

        // Non‑existent overload (e.g., foo with 2 args) should return null.
        // ReflectionUtils may throw IllegalArgumentException, so we treat that as “not found”.
        Method mNone;
        try {
            mNone = ReflectionUtils.getMethod(instance, "foo", 2);
        } catch (IllegalArgumentException e) {
            mNone = null;
        }
        assertNull("No method foo with 2 args should be found", mNone);
    }
}
