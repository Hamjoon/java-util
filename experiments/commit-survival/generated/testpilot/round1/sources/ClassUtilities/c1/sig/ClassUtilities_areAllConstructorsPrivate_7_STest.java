package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ClassUtilities_areAllConstructorsPrivate_7_STest {

    // Class with a single private constructor – should return true
    private static class PrivateCtorClass {
        private PrivateCtorClass() {}
    }

    // Class with a public constructor – should return false
    public static class PublicCtorClass {
        public PublicCtorClass() {}
    }

    // Class with package‑private (default) constructor – should return false
    static class PackageCtorClass {
        PackageCtorClass() {}
    }

    // Class with a protected constructor – should return false
    protected static class ProtectedCtorClass {
        protected ProtectedCtorClass() {}
    }

    // Class with multiple constructors, one of which is public – should return false
    static class MixedCtorClass {
        private MixedCtorClass(int x) {}
        public MixedCtorClass() {}
    }

    // Class with no explicit constructors (compiler supplies a public default) – should return false
    static class NoCtorClass {}

    @Test
    public void testAreAllConstructorsPrivate() {
        // Positive case: all constructors are private
        assertTrue("All constructors are private", ClassUtilities.areAllConstructorsPrivate(PrivateCtorClass.class));

        // Negative cases: at least one non‑private constructor
        assertFalse("Public constructor should cause false",
                ClassUtilities.areAllConstructorsPrivate(PublicCtorClass.class));
        assertFalse("Package‑private constructor should cause false",
                ClassUtilities.areAllConstructorsPrivate(PackageCtorClass.class));
        assertFalse("Protected constructor should cause false",
                ClassUtilities.areAllConstructorsPrivate(ProtectedCtorClass.class));
        assertFalse("Mixed constructors (private + public) should cause false",
                ClassUtilities.areAllConstructorsPrivate(MixedCtorClass.class));
        assertFalse("No explicit constructors (public default) should cause false",
                ClassUtilities.areAllConstructorsPrivate(NoCtorClass.class));
    }
}
