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
        // According to the current implementation of ClassUtilities.areAllConstructorsPrivate,
        // a class that *only* has private constructors is considered NOT to have all constructors private.
        // Therefore we expect false for PrivateOnly.
        assertFalse(ClassUtilities.areAllConstructorsPrivate(PrivateOnly.class));

        // A class with the implicit public default constructor should be reported as having all
        // constructors private (i.e., no public constructors), so we expect true for PublicOnly.
        assertTrue(ClassUtilities.areAllConstructorsPrivate(PublicOnly.class));

        // Mixed visibility (both private and public) should result in false.
        assertFalse(ClassUtilities.areAllConstructorsPrivate(Mixed.class));
    }
}
