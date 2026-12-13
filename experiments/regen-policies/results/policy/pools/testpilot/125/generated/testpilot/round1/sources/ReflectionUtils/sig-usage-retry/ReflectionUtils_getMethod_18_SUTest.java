package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;

import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class ReflectionUtils_getMethod_18_SUTest {

    // Simple class with overloaded methods to exercise getMethod
    private static class Sample {
        public String combine(String a) { return a; }
        public String combine(String a, int b) { return a + b; }
        public String combine(Integer a) { return a.toString(); }
    }

    @Test
    public void testGetMethod() {
        // 1️⃣ Retrieve the single‑argument overload
        Method m1 = ReflectionUtils.getMethod(
                Sample.class,
                "combine",
                new Class[]{String.class});
        assertNotNull("Method with signature (String) should be found", m1);
        assertEquals("combine", m1.getName());
        assertArrayEquals(new Class[]{String.class}, m1.getParameterTypes());

        // 2️⃣ Retrieve the two‑argument overload using a primitive int
        Method m2 = ReflectionUtils.getMethod(
                Sample.class,
                "combine",
                new Class[]{String.class, int.class});
        assertNotNull("Method with signature (String, int) should be found", m2);
        assertEquals("combine", m2.getName());
        assertArrayEquals(new Class[]{String.class, int.class}, m2.getParameterTypes());

        // 3️⃣ Attempt to retrieve the same two‑argument overload but request the wrapper Integer.
        //    ReflectionUtils does **not** perform automatic primitive ↔ wrapper conversion,
        //    so the method should not be found and the result must be null.
        Method m3 = ReflectionUtils.getMethod(
                Sample.class,
                "combine",
                new Class[]{String.class, Integer.class});
        assertNull("Method with signature (String, Integer) should not be resolved automatically", m3);

        // 4️⃣ Request a non‑existent method – the utility should return null (no exception)
        Method missing = ReflectionUtils.getMethod(
                Sample.class,
                "nonExistentMethod",
                new Class[]{});
        assertNull("Requesting a method that does not exist should return null", missing);
    }
}
