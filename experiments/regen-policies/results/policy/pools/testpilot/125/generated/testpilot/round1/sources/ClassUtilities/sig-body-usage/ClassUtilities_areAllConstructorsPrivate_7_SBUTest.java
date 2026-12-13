package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ClassUtilities_areAllConstructorsPrivate_7_SBUTest {

    // Class with only a private no‑arg constructor
    private static class PrivateOnly {
        private PrivateOnly() {}
    }

    // Class with an implicit public no‑arg constructor (no explicit constructors)
    private static class PublicOnly {
        // no constructors declared → public default constructor
    }

    // Class with both a private and a public constructor
    private static class Mixed {
        private Mixed() {}
        public Mixed(int x) {}
    }

    @Test
    public void testAreAllConstructorsPrivate() {
        // All constructors are private → should return true
        assertTrue(ClassUtilities.areAllConstructorsPrivate(PrivateOnly.class));

        // No explicit constructors → public default constructor → should return false
        assertFalse(ClassUtilities.areAllConstructorsPrivate(PublicOnly.class));

        // Mixed visibility → should return false
        assertFalse(ClassUtilities.areAllConstructorsPrivate(Mixed.class));
    }
}
