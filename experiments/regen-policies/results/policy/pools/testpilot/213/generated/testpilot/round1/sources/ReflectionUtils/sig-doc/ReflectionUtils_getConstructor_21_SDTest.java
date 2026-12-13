package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;

import java.lang.reflect.Constructor;

import static org.junit.Assert.*;

public class ReflectionUtils_getConstructor_21_SDTest {

    /** Class with public constructors */
    static class PublicCtor {
        public PublicCtor() {}
        public PublicCtor(String s, int i) {}
    }

    /** Class with private constructors */
    static class PrivateCtor {
        private PrivateCtor() {}
        private PrivateCtor(double d) {}
    }

    /** Class with a protected constructor */
    static class ProtectedCtor {
        protected ProtectedCtor() {}
    }

    /** Class with a package‑private (default) constructor */
    static class PackageCtor {
        PackageCtor() {}
    }

    @Test
    public void testGetConstructor() {
        // ----- public constructors -------------------------------------------------
        Constructor<?> publicNoArg = ReflectionUtils.getConstructor(PublicCtor.class);
        assertNotNull("Public no‑arg constructor should be found", publicNoArg);
        assertEquals(PublicCtor.class, publicNoArg.getDeclaringClass());
        assertEquals(0, publicNoArg.getParameterTypes().length);
        assertTrue("Public constructor should be accessible", publicNoArg.isAccessible());

        Constructor<?> publicWithArgs = ReflectionUtils.getConstructor(PublicCtor.class, String.class, int.class);
        assertNotNull("Public constructor with (String,int) should be found", publicWithArgs);
        assertArrayEquals(new Class<?>[]{String.class, int.class}, publicWithArgs.getParameterTypes());
        assertTrue(publicWithArgs.isAccessible());

        // ----- private constructors ------------------------------------------------
        Constructor<?> privateNoArg = ReflectionUtils.getConstructor(PrivateCtor.class);
        assertNotNull("Private no‑arg constructor should be found", privateNoArg);
        assertEquals(0, privateNoArg.getParameterTypes().length);
        assertTrue("Private constructor should be made accessible", privateNoArg.isAccessible());

        // ----- protected constructor -----------------------------------------------
        Constructor<?> protectedCtor = ReflectionUtils.getConstructor(ProtectedCtor.class);
        assertNotNull("Protected constructor should be found", protectedCtor);
        assertTrue("Protected constructor should be made accessible", protectedCtor.isAccessible());

        // ----- package‑private constructor -----------------------------------------
        Constructor<?> packageCtor = ReflectionUtils.getConstructor(PackageCtor.class);
        assertNotNull("Package‑private constructor should be found", packageCtor);
        assertTrue("Package‑private constructor should be made accessible", packageCtor.isAccessible());

        // ----- non‑existent constructor --------------------------------------------
        Constructor<?> missing = ReflectionUtils.getConstructor(PublicCtor.class, Long.class);
        assertNull("Lookup for a non‑existent constructor must return null", missing);

        // ----- null class argument -------------------------------------------------
        try {
            ReflectionUtils.getConstructor(null);
            fail("Calling getConstructor with a null class must throw IllegalArgumentException");
        } catch (IllegalArgumentException expected) {
            // expected exception
        }
    }
}
