package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;

import java.lang.reflect.Constructor;

import static org.junit.Assert.*;

public class ReflectionUtils_getConstructor_21_SBUTest {

    // A class with a private constructor that takes (String, int)
    private static class PrivateCtorClass {
        private PrivateCtorClass(String s, int i) {
            // no‑op
        }
    }

    @Test
    public void testGetConstructor() {
        // 1. Retrieve the existing private constructor
        Constructor<?> ctor = ReflectionUtils.getConstructor(
                PrivateCtorClass.class,
                String.class,
                int.class);

        assertNotNull("Constructor should be found", ctor);
        assertEquals("Constructor should have two parameters", 2, ctor.getParameterCount());
        assertArrayEquals("Parameter types should match",
                new Class[]{String.class, int.class},
                ctor.getParameterTypes());

        // The ReflectionUtils implementation tries to make the constructor accessible
        // (setAccessible(true)).  In JDK 8 the isAccessible() method reflects that.
        // In newer JDKs the method is deprecated but still returns the flag.
        assertTrue("Constructor should be accessible", ctor.isAccessible());

        // 2. Request a constructor that does NOT exist – should return null
        Constructor<?> missing = ReflectionUtils.getConstructor(
                PrivateCtorClass.class,
                double.class);

        assertNull("Non‑existent constructor should return null", missing);
    }
}
