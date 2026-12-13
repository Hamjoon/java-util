package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import java.lang.reflect.Constructor;
import static org.junit.Assert.*;

public class ReflectionUtils_getConstructor_21_SBDUTest {

    // Various inner classes with different constructor visibilities
    public static class PublicCtor {
        public PublicCtor() {}
        public PublicCtor(String s, int i) {}
    }

    private static class PrivateCtor {
        private PrivateCtor() {}
        private PrivateCtor(String s) {}
    }

    protected static class ProtectedCtor {
        protected ProtectedCtor(double d) {}
    }

    static class PackageCtor {
        PackageCtor(boolean b) {}
    }

    static class NoMatch {
        NoMatch() {}
    }

    @Test
    public void testGetConstructor() {
        // 1. Public constructor
        Constructor<?> pub = ReflectionUtils.getConstructor(PublicCtor.class, String.class, int.class);
        assertNotNull("Public constructor should be found", pub);
        assertArrayEquals(new Class[]{String.class, int.class}, pub.getParameterTypes());

        // 2. Private constructor
        Constructor<?> priv = ReflectionUtils.getConstructor(PrivateCtor.class, String.class);
        assertNotNull("Private constructor should be found", priv);
        assertArrayEquals(new Class[]{String.class}, priv.getParameterTypes());

        // 3. Protected constructor
        Constructor<?> prot = ReflectionUtils.getConstructor(ProtectedCtor.class, double.class);
        assertNotNull("Protected constructor should be found", prot);
        assertArrayEquals(new Class[]{double.class}, prot.getParameterTypes());

        // 4. Package‑private constructor
        Constructor<?> pack = ReflectionUtils.getConstructor(PackageCtor.class, boolean.class);
        assertNotNull("Package‑private constructor should be found", pack);
        assertArrayEquals(new Class[]{boolean.class}, pack.getParameterTypes());

        // 5. Non‑existent constructor returns null
        Constructor<?> none = ReflectionUtils.getConstructor(NoMatch.class, String.class);
        assertNull("Non‑existent constructor should return null", none);

        // 6. Caching – the same Constructor instance should be returned on repeated look‑ups
        Constructor<?> pubAgain = ReflectionUtils.getConstructor(PublicCtor.class, String.class, int.class);
        assertSame("Constructor should be cached and identical on second lookup", pub, pubAgain);

        // 7. Null class argument throws IllegalArgumentException
        try {
            ReflectionUtils.getConstructor(null, String.class);
            fail("Expected IllegalArgumentException when class argument is null");
        } catch (IllegalArgumentException expected) {
            // expected exception
        }
    }
}
