package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import java.lang.reflect.Constructor;
import java.lang.reflect.Modifier;
import static org.junit.Assert.*;

public class ReflectionUtils_getConstructor_20_SBDTest {

    // Class with a public no‑arg constructor
    public static class PublicNoArg {
        public PublicNoArg() {}
    }

    // Class with a private constructor that takes two arguments
    public static class PrivateCtor {
        private PrivateCtor(String s, int i) {}
    }

    @Test
    public void testGetConstructor() throws Exception {
        // ----- public constructor -----
        Constructor<?> publicCtor = ReflectionUtils.getConstructor(PublicNoArg.class);
        assertNotNull("Public constructor should be found", publicCtor);
        assertTrue("Public constructor should be public",
                Modifier.isPublic(publicCtor.getModifiers()));
        Object publicInstance = publicCtor.newInstance();
        assertTrue("Instance should be of type PublicNoArg",
                publicInstance instanceof PublicNoArg);

        // ----- private constructor -----
        Constructor<?> privateCtor = ReflectionUtils.getConstructor(
                PrivateCtor.class, String.class, int.class);
        assertNotNull("Private constructor should be found", privateCtor);
        assertFalse("Private constructor should not be public",
                Modifier.isPublic(privateCtor.getModifiers()));
        // In Java 9+ use canAccess, otherwise fall back to isAccessible()
        boolean accessible = privateCtor.canAccess(null) || privateCtor.isAccessible();
        assertTrue("Private constructor should have been made accessible", accessible);
        Object privateInstance = privateCtor.newInstance("test", 42);
        assertTrue("Instance should be of type PrivateCtor",
                privateInstance instanceof PrivateCtor);

        // ----- caching behavior (same reference on subsequent calls) -----
        Constructor<?> publicCtor2 = ReflectionUtils.getConstructor(PublicNoArg.class);
        Constructor<?> privateCtor2 = ReflectionUtils.getConstructor(
                PrivateCtor.class, String.class, int.class);
        assertSame("Public constructor should be cached", publicCtor, publicCtor2);
        assertSame("Private constructor should be cached", privateCtor, privateCtor2);

        // ----- null class argument should throw IllegalArgumentException -----
        try {
            ReflectionUtils.getConstructor(null);
            fail("Expected IllegalArgumentException when class argument is null");
        } catch (IllegalArgumentException expected) {
            // expected exception
        }
    }
}
