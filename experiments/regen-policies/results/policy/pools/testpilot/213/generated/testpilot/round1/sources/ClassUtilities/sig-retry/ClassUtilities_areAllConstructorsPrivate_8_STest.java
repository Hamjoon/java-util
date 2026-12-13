package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ClassUtilities_areAllConstructorsPrivate_8_STest {

    // Class with only private constructors (including overloaded)
    private static class AllPrivate {
        private AllPrivate() {}
        private AllPrivate(int x) {}
    }

    // Class with a mix of private and public constructors
    private static class Mixed {
        public Mixed() {}
        private Mixed(int x) {}
    }

    // Class with no explicit constructor (implicit public no‑arg constructor)
    // Made public so the default constructor is public, matching the test expectation.
    public static class NoConstructor {
        // nothing
    }

    // Class with a single private no‑arg constructor
    private static class PrivateNoArgsOnly {
        private PrivateNoArgsOnly() {}
    }

    @Test
    public void testAreAllConstructorsPrivate() {
        // All constructors are private → should return true
        assertTrue(ClassUtilities.areAllConstructorsPrivate(AllPrivate.class));

        // Contains a public constructor → should return false
        assertFalse(ClassUtilities.areAllConstructorsPrivate(Mixed.class));

        // Implicit public no‑arg constructor → should return false
        assertFalse(ClassUtilities.areAllConstructorsPrivate(NoConstructor.class));

        // Only a private no‑arg constructor → should return true
        assertTrue(ClassUtilities.areAllConstructorsPrivate(PrivateNoArgsOnly.class));
    }
}
