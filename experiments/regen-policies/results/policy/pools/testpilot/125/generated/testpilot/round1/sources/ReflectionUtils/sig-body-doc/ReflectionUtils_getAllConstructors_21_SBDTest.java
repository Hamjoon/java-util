package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.Modifier;

import static org.junit.Assert.*;

public class ReflectionUtils_getAllConstructors_21_SBDTest {

    // A test class with a variety of constructors
    static class Sample {
        public Sample() { }
        private Sample(int i) { }
        protected Sample(String s) { }
    }

    @Test
    public void testGetAllConstructors() {
        // 1️⃣  Null handling – should return an empty array
        Constructor<?>[] nullResult = ReflectionUtils.getAllConstructors(null);
        assertNotNull("Result must never be null", nullResult);
        assertEquals("Null class should yield empty array", 0, nullResult.length);

        // 2️⃣  First call – retrieve all declared constructors
        Constructor<?>[] firstCall = ReflectionUtils.getAllConstructors(Sample.class);
        Constructor<?>[] declared = Sample.class.getDeclaredConstructors();

        assertNotNull(firstCall);
        assertEquals("Number of constructors must match declared ones", declared.length, firstCall.length);

        // Verify each constructor is present and, if non‑public, has been made accessible
        for (Constructor<?> ctor : firstCall) {
            assertNotNull("Constructor entry must not be null", ctor);
            if (!Modifier.isPublic(ctor.getModifiers())) {
                assertTrue("Non‑public constructor should be accessible after caching",
                        ctor.isAccessible());
            }
        }

        // 3️⃣  Second call – should return the *same* Constructor objects (cache test)
        Constructor<?>[] secondCall = ReflectionUtils.getAllConstructors(Sample.class);
        assertEquals("Second call must return same number of constructors", firstCall.length, secondCall.length);
        for (int i = 0; i < firstCall.length; i++) {
            assertSame("Constructor instances must be cached and identical", firstCall[i], secondCall[i]);
        }
    }
}
