package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;

import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class ReflectionUtils_getMethod_19_SBDUTest {

    // Base class with several overloads of the same method name
    static class Base {
        // protected method with two parameters
        protected String foo(String s, Integer i) {
            return "Base:protected:" + s + ":" + i;
        }

        // private method with two parameters (different types)
        @SuppressWarnings("unused")
        private String foo(String s, String t) {
            return "Base:private:" + s + ":" + t;
        }
    }

    // Derived class adds a public overload and overrides one
    static class Derived extends Base {
        // public method – should be selected as most accessible
        public String foo(String s, int i) {
            return "Derived:" + s + ":" + i;
        }

        // another overload with three parameters (should not be selected for argCount=2)
        public String foo(String s, int i, double d) {
            return "Derived:extra:" + s + ":" + i + ":" + d;
        }
    }

    @Test
    public void testGetMethod() throws Exception {
        Derived obj = new Derived();

        // First lookup – should select the public method declared in Derived
        Method m1 = ReflectionUtils.getMethod(obj, "foo", 2);
        assertNotNull("Method should not be null", m1);
        assertEquals("Method should be declared in Derived", Derived.class, m1.getDeclaringClass());
        // The utility tries to make the method accessible
        assertTrue("Method should be accessible", m1.isAccessible());

        // Verify that the method works via ReflectionUtils.call
        Object result = ReflectionUtils.call(obj, m1, "hello", 5);
        assertEquals("Derived:hello:5", result);

        // Second lookup – should return the cached Method instance (identical)
        Method m2 = ReflectionUtils.getMethod(obj, "foo", 2);
        assertSame("Cached method should be returned", m1, m2);

        // Negative argCount should throw IllegalArgumentException
        try {
            ReflectionUtils.getMethod(obj, "foo", -1);
            fail("Expected IllegalArgumentException for negative argCount");
        } catch (IllegalArgumentException ignored) {
        }

        // Non‑existent method name should also throw IllegalArgumentException
        try {
            ReflectionUtils.getMethod(obj, "doesNotExist", 1);
            fail("Expected IllegalArgumentException for missing method");
        } catch (IllegalArgumentException ignored) {
        }
    }
}
