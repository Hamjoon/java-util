package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import java.lang.reflect.Constructor;
import static org.junit.Assert.*;

public class ReflectionUtils_getConstructor_20_SUTest {

    // Simple class with several constructors to exercise ReflectionUtils#getConstructor
    static class Sample {
        public Sample() { }
        public Sample(String s, int i) { }
        private Sample(int i, String s) { }
    }

    @Test
    public void testGetConstructor() {
        // 1. Positive case – public constructor (String, int) should be found
        Constructor<?> ctor = ReflectionUtils.getConstructor(Sample.class, String.class, int.class);
        assertNotNull("Constructor with (String, int) should be found", ctor);
        Class<?>[] params = ctor.getParameterTypes();
        assertArrayEquals("Parameter types must match the requested signature",
                new Class<?>[]{String.class, int.class}, params);
        // The returned constructor should be the same as the one obtained via reflection directly
        try {
            Constructor<Sample> direct = Sample.class.getDeclaredConstructor(String.class, int.class);
            assertEquals("Returned constructor must be identical to the reflective one", direct, ctor);
        } catch (NoSuchMethodException e) {
            fail("Direct reflection failed to locate the expected constructor");
        }

        // 2. Negative case – private constructor (int, String) is not public; getConstructor should return null
        Constructor<?> privateCtor = ReflectionUtils.getConstructor(Sample.class, int.class, String.class);
        assertNull("Private constructor (int, String) should not be returned by getConstructor", privateCtor);

        // 3. Negative case – non‑existent signature should also return null
        Constructor<?> missingCtor = ReflectionUtils.getConstructor(Sample.class, double.class);
        assertNull("Constructor with (double) does not exist and should return null", missingCtor);
    }
}
