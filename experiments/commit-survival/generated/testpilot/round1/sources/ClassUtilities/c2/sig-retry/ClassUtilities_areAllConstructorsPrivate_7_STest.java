package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ClassUtilities_areAllConstructorsPrivate_7_STest {

    // Class with only private constructors
    private static class PrivateCtorClass {
        private PrivateCtorClass() {}
        private PrivateCtorClass(int x) {}
    }

    // Class with a public constructor
    private static class PublicCtorClass {
        public PublicCtorClass() {}
    }

    // Class with no explicit constructors (implicit public no‑arg constructor)
    private static class DefaultCtorClass {
        // no constructors declared
    }

    // Class with a protected constructor
    private static class ProtectedCtorClass {
        protected ProtectedCtorClass() {}
    }

    @Test
    public void testAreAllConstructorsPrivate() {
        // All constructors are private → should return true
        assertTrue("All constructors are private",
                ClassUtilities.areAllConstructorsPrivate(PrivateCtorClass.class));

        // Public constructor present → should return false
        assertFalse("Public constructor makes the result false",
                ClassUtilities.areAllConstructorsPrivate(PublicCtorClass.class));

        // Implicit public constructor → should return true (no declared constructors)
        assertTrue("Implicit public constructor (no declared constructors) makes the result true",
                ClassUtilities.areAllConstructorsPrivate(DefaultCtorClass.class));

        // Protected constructor present → should return false
        assertFalse("Protected constructor makes the result false",
                ClassUtilities.areAllConstructorsPrivate(ProtectedCtorClass.class));
    }
}
