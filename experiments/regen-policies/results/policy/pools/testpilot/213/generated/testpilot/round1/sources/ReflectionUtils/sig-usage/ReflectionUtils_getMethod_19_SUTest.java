package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;

import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class ReflectionUtils_getMethod_19_SUTest {

    // Simple class hierarchy to exercise method lookup, overloads and inheritance
    static class BaseClass {
        public void baseMethod(int i) { /* no‑op */ }
        protected void protectedBase(String s) { /* no‑op */ }
    }

    static class DerivedClass extends BaseClass {
        // overloads
        public void overloaded(String s) { /* no‑op */ }
        public void overloaded(Integer i) { /* no‑op */ }

        // private method (should still be found via reflection)
        private void privateMethod(double d) { /* no‑op */ }
    }

    @Test
    public void testGetMethod() throws Exception {
        // 1. Retrieve an overloaded method by exact parameter type
        Method mString = ReflectionUtils.getMethod(
                DerivedClass.class,
                "overloaded",
                new Class<?>[]{String.class});
        assertNotNull("Method 'overloaded(String)' should be found", mString);
        assertEquals("overloaded", mString.getName());
        assertArrayEquals(new Class<?>[]{String.class}, mString.getParameterTypes());

        // 2. Retrieve the other overload
        Method mInteger = ReflectionUtils.getMethod(
                DerivedClass.class,
                "overloaded",
                new Class<?>[]{Integer.class});
        assertNotNull("Method 'overloaded(Integer)' should be found", mInteger);
        assertEquals("overloaded", mInteger.getName());
        assertArrayEquals(new Class<?>[]{Integer.class}, mInteger.getParameterTypes());

        // 3. Retrieve a method declared in a superclass
        Method mBase = ReflectionUtils.getMethod(
                DerivedClass.class,
                "baseMethod",
                new Class<?>[]{int.class});
        assertNotNull("Inherited method 'baseMethod(int)' should be found", mBase);
        assertEquals("baseMethod", mBase.getName());
        assertArrayEquals(new Class<?>[]{int.class}, mBase.getParameterTypes());

        // 4. Retrieve a protected method from the superclass
        Method mProtected = ReflectionUtils.getMethod(
                DerivedClass.class,
                "protectedBase",
                new Class<?>[]{String.class});
        assertNotNull("Protected method 'protectedBase(String)' should be found", mProtected);
        assertEquals("protectedBase", mProtected.getName());
        assertArrayEquals(new Class<?>[]{String.class}, mProtected.getParameterTypes());

        // 5. Retrieve a private method declared in the class itself
        Method mPrivate = ReflectionUtils.getMethod(
                DerivedClass.class,
                "privateMethod",
                new Class<?>[]{double.class});
        assertNotNull("Private method 'privateMethod(double)' should be found", mPrivate);
        assertEquals("privateMethod", mPrivate.getName());
        assertArrayEquals(new Class<?>[]{double.class}, mPrivate.getParameterTypes());

        // 6. Verify that a non‑existent method returns null (or throws, depending on implementation)
        // ReflectionUtils#getMethod is expected to return null when not found.
        Method notFound = ReflectionUtils.getMethod(
                DerivedClass.class,
                "nonExistent",
                new Class<?>[]{});
        assertNull("Non‑existent method should return null", notFound);
    }
}
