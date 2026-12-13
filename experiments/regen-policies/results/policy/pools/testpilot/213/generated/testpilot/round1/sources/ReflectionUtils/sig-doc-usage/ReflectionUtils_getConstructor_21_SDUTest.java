package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Constructor;

/**
 * Tests for {@link ReflectionUtils#getConstructor(Class, Class[])}.
 */
public class ReflectionUtils_getConstructor_21_SDUTest {

    // ---------- Test fixtures ----------
    public static class PublicCtorClass {
        public PublicCtorClass() {}
        public PublicCtorClass(String s) {}
    }

    static class PackageCtorClass {
        PackageCtorClass(int i) {}
    }

    protected static class ProtectedCtorClass {
        protected ProtectedCtorClass(double d) {}
    }

    private static class PrivateCtorClass {
        private PrivateCtorClass(long l) {}
    }

    // ---------- Test ----------
    @Test
    public void testGetConstructor() {
        // 1. Public constructor
        Constructor<?> pub = ReflectionUtils.getConstructor(PublicCtorClass.class, String.class);
        assertNotNull("Public constructor should be found", pub);
        assertArrayEquals(new Class<?>[]{String.class}, pub.getParameterTypes());

        // 2. Private constructor (should be made accessible)
        Constructor<?> priv = ReflectionUtils.getConstructor(PrivateCtorClass.class, long.class);
        assertNotNull("Private constructor should be found", priv);
        assertArrayEquals(new Class<?>[]{long.class}, priv.getParameterTypes());
        assertTrue("Private constructor should be accessible", priv.isAccessible());

        // 3. Protected constructor
        Constructor<?> prot = ReflectionUtils.getConstructor(ProtectedCtorClass.class, double.class);
        assertNotNull("Protected constructor should be found", prot);
        assertArrayEquals(new Class<?>[]{double.class}, prot.getParameterTypes());

        // 4. Package‑private constructor
        Constructor<?> pack = ReflectionUtils.getConstructor(PackageCtorClass.class, int.class);
        assertNotNull("Package‑private constructor should be found", pack);
        assertArrayEquals(new Class<?>[]{int.class}, pack.getParameterTypes());

        // 5. Missing constructor returns null
        Constructor<?> missing = ReflectionUtils.getConstructor(PublicCtorClass.class, double.class);
        assertNull("Non‑existing constructor should return null", missing);

        // 6. Null class argument throws IllegalArgumentException
        try {
            ReflectionUtils.getConstructor(null, String.class);
            fail("Expected IllegalArgumentException for null class argument");
        } catch (IllegalArgumentException expected) {
            // expected path
        }
    }
}
