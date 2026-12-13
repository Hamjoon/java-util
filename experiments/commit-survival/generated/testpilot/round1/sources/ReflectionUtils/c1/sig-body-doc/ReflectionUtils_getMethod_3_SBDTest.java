package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import java.lang.reflect.Method;
import static org.junit.Assert.*;

public class ReflectionUtils_getMethod_3_SBDTest {

    // Simple class hierarchy to exercise inheritance and parameter handling
    public static class Base {
        public void baseMethod() { /* no‑op */ }
    }

    public static class Derived extends Base {
        public String derivedMethod(String s, int i) { return s + i; }
    }

    @Test
    public void testGetMethod() {
        // 1️⃣ Retrieve a no‑arg method declared in a superclass (inheritance)
        Method m1 = ReflectionUtils.getMethod(Derived.class, "baseMethod", null);
        assertNotNull("baseMethod should be found via inheritance", m1);
        assertEquals("Method name should match", "baseMethod", m1.getName());
        assertEquals("Declaring class should be Base", Base.class, m1.getDeclaringClass());

        // 2️⃣ Retrieve a method with parameters
        Class<?>[] paramTypes = new Class<?>[]{String.class, int.class};
        Method m2 = ReflectionUtils.getMethod(Derived.class, "derivedMethod", paramTypes);
        assertNotNull("derivedMethod should be found", m2);
        assertEquals("Method name should match", "derivedMethod", m2.getName());
        assertArrayEquals("Parameter types should match", paramTypes, m2.getParameterTypes());

        // 3️⃣ Verify caching – a second lookup returns the *same* Method instance
        Method m1Again = ReflectionUtils.getMethod(Derived.class, "baseMethod", null);
        Method m2Again = ReflectionUtils.getMethod(Derived.class, "derivedMethod", paramTypes);
        assertSame("Cached Method instance should be returned for baseMethod", m1, m1Again);
        assertSame("Cached Method instance should be returned for derivedMethod", m2, m2Again);

        // 4️⃣ Verify that a non‑existent method yields null rather than throwing
        Method missing = ReflectionUtils.getMethod(Derived.class, "nonExistent", null);
        assertNull("Lookup of a non‑existent method should return null", missing);

        // 5️⃣ Verify that an empty array works the same as null for a no‑arg method
        Method m1Empty = ReflectionUtils.getMethod(Derived.class, "baseMethod", new Class<?>[0]);
        assertSame("Empty array should be treated like null for no‑arg lookup", m1, m1Empty);
    }
}
