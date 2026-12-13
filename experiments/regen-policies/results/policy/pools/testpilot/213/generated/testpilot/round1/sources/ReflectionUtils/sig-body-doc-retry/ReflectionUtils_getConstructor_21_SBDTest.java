package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;

import java.lang.reflect.Constructor;

import static org.junit.Assert.*;

public class ReflectionUtils_getConstructor_21_SBDTest {

    // ----- Helper classes for the test -----
    // Must be static (or top‑level) so they do not have an implicit outer‑class parameter.
    static class PrivateCtor {
        private PrivateCtor(String s) {
        }
    }

    static class NoMatchingCtor {
        public NoMatchingCtor() {
        }
    }

    @Test
    public void testGetConstructor() {
        // 1. Retrieve a private constructor – should be found and made accessible
        Constructor<?> ctor = ReflectionUtils.getConstructor(PrivateCtor.class, String.class);
        assertNotNull("Constructor should be found", ctor);
        assertEquals("Parameter type should be String", String.class, ctor.getParameterTypes()[0]);
        // Since trySetAccessible is called, the constructor should be accessible
        assertTrue("Constructor should be accessible", ctor.canAccess(null));

        // 2. Verify caching – a second call returns the same Constructor instance
        Constructor<?> ctorAgain = ReflectionUtils.getConstructor(PrivateCtor.class, String.class);
        assertSame("Constructor should be cached and identical on subsequent calls", ctor, ctorAgain);

        // 3. Request a non‑existent constructor – should return null (and be cached as miss)
        Constructor<?> missing = ReflectionUtils.getConstructor(PrivateCtor.class, Integer.class);
        assertNull("Non‑existent constructor should return null", missing);
        // second lookup for the same miss should also be null
        Constructor<?> missingAgain = ReflectionUtils.getConstructor(PrivateCtor.class, Integer.class);
        assertNull("Cached miss should still be null", missingAgain);

        // 4. Verify that a class with no matching constructor also yields null
        Constructor<?> noMatch = ReflectionUtils.getConstructor(NoMatchingCtor.class, String.class);
        assertNull("Class without matching constructor should return null", noMatch);

        // 5. Passing a null class argument must throw IllegalArgumentException
        try {
            ReflectionUtils.getConstructor(null, String.class);
            fail("Expected IllegalArgumentException when class argument is null");
        } catch (IllegalArgumentException expected) {
            // expected exception
        }
    }
}
