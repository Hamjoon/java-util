package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;

import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class ReflectionUtils_getMethod_3_STest {

    // Simple inheritance hierarchy to exercise getMethod
    static class Base {
        // Changed to public so that ReflectionUtils.getMethod can locate it via inheritance
        public void baseMethod(String s) { /* no‑op */ }
    }

    static class Derived extends Base {
        public void foo(int i) { /* no‑op */ }
        public void foo(String s) { /* no‑op */ }
    }

    @Test
    public void testGetMethod() {
        // 1. Retrieve an inherited public method
        Method inherited = ReflectionUtils.getMethod(Derived.class,
                "baseMethod",
                new Class[]{String.class});
        assertNotNull("Inherited method should be found", inherited);
        assertEquals("Method name should match", "baseMethod", inherited.getName());
        assertEquals("Declaring class should be Base", Base.class, inherited.getDeclaringClass());
        assertArrayEquals("Parameter types should match",
                new Class[]{String.class},
                inherited.getParameterTypes());

        // 2. Retrieve an overloaded method (String version)
        Method overloaded = ReflectionUtils.getMethod(Derived.class,
                "foo",
                new Class[]{String.class});
        assertNotNull("Overloaded method should be found", overloaded);
        assertEquals("Method name should match", "foo", overloaded.getName());
        assertEquals("Declaring class should be Derived", Derived.class, overloaded.getDeclaringClass());
        assertArrayEquals("Parameter types should match",
                new Class[]{String.class},
                overloaded.getParameterTypes());

        // 3. Verify that a non‑existent method returns null (the contract of ReflectionUtils#getMethod)
        Method missing = ReflectionUtils.getMethod(Derived.class,
                "doesNotExist",
                new Class[]{});
        assertNull("Non‑existent method should return null", missing);
    }
}
