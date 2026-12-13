package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import java.lang.reflect.Constructor;
import static org.junit.Assert.*;

public class ReflectionUtils_getConstructor_20_SDTest {

    // Various visibility constructors for testing
    public static class PublicClass {
        public PublicClass() {}
        public PublicClass(String s) {}
    }

    static class PackageClass {
        PackageClass() {}
        PackageClass(int i) {}
    }

    protected static class ProtectedClass {
        protected ProtectedClass() {}
        protected ProtectedClass(double d) {}
    }

    private static class PrivateClass {
        private PrivateClass() {}
        private PrivateClass(boolean b) {}
    }

    @Test
    public void testGetConstructor() {
        // 1. Public no‑arg constructor
        Constructor<?> publicNoArg = ReflectionUtils.getConstructor(PublicClass.class);
        assertNotNull("Public no‑arg constructor should be found", publicNoArg);
        assertEquals(PublicClass.class, publicNoArg.getDeclaringClass());

        // 2. Public constructor with a parameter
        Constructor<?> publicWithParam = ReflectionUtils.getConstructor(PublicClass.class, String.class);
        assertNotNull("Public constructor with String parameter should be found", publicWithParam);
        assertEquals(PublicClass.class, publicWithParam.getDeclaringClass());

        // 3. Private no‑arg constructor
        Constructor<?> privateNoArg = ReflectionUtils.getConstructor(PrivateClass.class);
        assertNotNull("Private no‑arg constructor should be found", privateNoArg);
        assertEquals(PrivateClass.class, privateNoArg.getDeclaringClass());

        // 4. Private constructor with a parameter
        Constructor<?> privateWithParam = ReflectionUtils.getConstructor(PrivateClass.class, boolean.class);
        assertNotNull("Private constructor with boolean parameter should be found", privateWithParam);
        assertEquals(PrivateClass.class, privateWithParam.getDeclaringClass());

        // 5. Protected constructor
        Constructor<?> protectedCtor = ReflectionUtils.getConstructor(ProtectedClass.class);
        assertNotNull("Protected no‑arg constructor should be found", protectedCtor);
        assertEquals(ProtectedClass.class, protectedCtor.getDeclaringClass());

        // 6. Package‑private constructor
        Constructor<?> packageCtor = ReflectionUtils.getConstructor(PackageClass.class);
        assertNotNull("Package‑private no‑arg constructor should be found", packageCtor);
        assertEquals(PackageClass.class, packageCtor.getDeclaringClass());

        // 7. Miss – constructor does not exist
        Constructor<?> missing = ReflectionUtils.getConstructor(PublicClass.class, Integer.class);
        assertNull("Constructor with Integer parameter does not exist, should return null", missing);

        // 8. IllegalArgumentException when class argument is null
        try {
            ReflectionUtils.getConstructor(null);
            fail("Calling getConstructor with null class should throw IllegalArgumentException");
        } catch (IllegalArgumentException expected) {
            // expected exception
        }
    }
}
