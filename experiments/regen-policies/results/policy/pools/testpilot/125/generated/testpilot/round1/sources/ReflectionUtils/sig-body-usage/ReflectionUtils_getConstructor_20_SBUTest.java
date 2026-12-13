package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import java.lang.reflect.Constructor;
import java.lang.reflect.Modifier;
import static org.junit.Assert.*;

public class ReflectionUtils_getConstructor_20_SBUTest {

    // -----------------------------------------------------------------
    // Helper classes used for the test
    // -----------------------------------------------------------------
    public static class PublicCtorClass {
        public PublicCtorClass(String s, int i) { }
    }

    public static class PrivateCtorClass {
        private PrivateCtorClass() { }
    }

    public static class NoMatchingCtorClass {
        private NoMatchingCtorClass() { }
    }

    @Test
    public void testGetConstructor() {
        // 1. Public constructor – should be found and returned
        Constructor<?> publicCtor = ReflectionUtils.getConstructor(
                PublicCtorClass.class,
                String.class,
                int.class);
        assertNotNull("Public constructor should be found", publicCtor);
        assertArrayEquals("Parameter types must match",
                new Class<?>[]{String.class, int.class},
                publicCtor.getParameterTypes());
        // The constructor is public, so it must already be accessible
        assertTrue("Public constructor should be public",
                Modifier.isPublic(publicCtor.getModifiers()));
        // Call again to verify caching (same instance should be returned)
        Constructor<?> publicCtorCached = ReflectionUtils.getConstructor(
                PublicCtorClass.class,
                String.class,
                int.class);
        assertSame("Cached constructor instance should be identical", publicCtor, publicCtorCached);

        // 2. Private no‑arg constructor – should be found and made accessible
        Constructor<?> privateCtor = ReflectionUtils.getConstructor(
                PrivateCtorClass.class);
        assertNotNull("Private constructor should be found", privateCtor);
        assertEquals("Private constructor should have no parameters",
                0, privateCtor.getParameterTypes().length);
        // Even though the constructor is private, ReflectionUtils should have called setAccessible(true)
        // The accessible flag can be inspected via canAccess(null) (Java 9+). For compatibility we just
        // ensure that invoking newInstance does not throw an IllegalAccessException.
        try {
            privateCtor.newInstance();
        } catch (Exception e) {
            fail("Private constructor should be accessible after ReflectionUtils processing: " + e);
        }

        // 3. Non‑existent constructor – should return null
        Constructor<?> missingCtor = ReflectionUtils.getConstructor(
                NoMatchingCtorClass.class,
                String.class);
        assertNull("Request for a non‑existent constructor must return null", missingCtor);
    }
}
