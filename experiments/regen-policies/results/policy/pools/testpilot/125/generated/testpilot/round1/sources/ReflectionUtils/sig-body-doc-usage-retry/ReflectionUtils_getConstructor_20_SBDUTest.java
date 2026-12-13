package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import java.lang.reflect.Constructor;
import java.lang.reflect.Modifier;
import static org.junit.Assert.*;

public class ReflectionUtils_getConstructor_20_SBDUTest {

    // Helper classes with various constructor visibilities
    static class PublicCtor {
        public PublicCtor(String s) {}
        private PublicCtor(double d) {}
    }

    static class PrivateCtor {
        private PrivateCtor(int i) {}
    }

    @Test
    public void testGetConstructor() {
        // 1. Retrieve a public constructor
        Constructor<?> publicCtor = ReflectionUtils.getConstructor(PublicCtor.class, String.class);
        assertNotNull("Public constructor should be found", publicCtor);
        // Public constructors are already accessible; the modifier must be public.
        assertTrue("Public constructor must be public",
                Modifier.isPublic(publicCtor.getModifiers()));
        // Cache check – second lookup should return the same Constructor instance
        Constructor<?> publicCtorAgain = ReflectionUtils.getConstructor(PublicCtor.class, String.class);
        assertSame("Public constructor should be cached", publicCtor, publicCtorAgain);

        // 2. Retrieve a private constructor – should be made accessible
        Constructor<?> privateCtor = ReflectionUtils.getConstructor(PrivateCtor.class, int.class);
        assertNotNull("Private constructor should be found", privateCtor);
        assertTrue("Private constructor should be made accessible",
                privateCtor.isAccessible());
        assertTrue("Original modifier must be private",
                Modifier.isPrivate(privateCtor.getModifiers()));
        // Cache check for private constructor
        Constructor<?> privateCtorAgain = ReflectionUtils.getConstructor(PrivateCtor.class, int.class);
        assertSame("Private constructor should be cached", privateCtor, privateCtorAgain);

        // 3. Request a non‑existent constructor – should return null
        // Use a parameter type that does not match any constructor of PublicCtor.
        Constructor<?> missingCtor = ReflectionUtils.getConstructor(PublicCtor.class, long.class);
        assertNull("Non‑existent constructor should return null", missingCtor);

        // 4. Pass a null class – should throw IllegalArgumentException
        try {
            ReflectionUtils.getConstructor(null, String.class);
            fail("Expected IllegalArgumentException when class argument is null");
        } catch (IllegalArgumentException expected) {
            // Expected path
        }
    }
}
