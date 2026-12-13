package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import java.lang.reflect.Constructor;
import static org.junit.Assert.*;

public class ReflectionUtils_getConstructor_21_SUTest {

    // Simple class with various constructors for testing
    public static class Sample {
        public Sample() {}
        public Sample(String s, int i) {}
        private Sample(double d) {}
    }

    @Test
    public void testGetConstructor() {
        // 1. Retrieve the public two‑argument constructor
        Constructor<?> twoArgCtor = ReflectionUtils.getConstructor(Sample.class, String.class, int.class);
        assertNotNull("Expected to find constructor with (String, int) parameters", twoArgCtor);
        assertEquals("Constructor should have two parameters", 2, twoArgCtor.getParameterCount());
        assertEquals("First parameter type should be String", String.class, twoArgCtor.getParameterTypes()[0]);
        assertEquals("Second parameter type should be int", int.class, twoArgCtor.getParameterTypes()[1]);

        // 2. Retrieve the public no‑argument constructor
        Constructor<?> noArgCtor = ReflectionUtils.getConstructor(Sample.class);
        assertNotNull("Expected to find no‑arg constructor", noArgCtor);
        assertEquals("No‑arg constructor should have zero parameters", 0, noArgCtor.getParameterCount());

        // 3. Attempt to retrieve a constructor that does not exist (e.g., long parameter)
        Constructor<?> missingCtor = ReflectionUtils.getConstructor(Sample.class, long.class);
        assertNull("Should return null when constructor with (long) does not exist", missingCtor);
    }
}
