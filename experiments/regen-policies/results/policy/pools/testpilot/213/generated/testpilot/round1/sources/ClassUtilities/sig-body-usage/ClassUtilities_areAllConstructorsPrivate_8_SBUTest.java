package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ClassUtilities_areAllConstructorsPrivate_8_SBUTest {

    // Class with a single private constructor – should return true
    private static class PrivateOnly {
        private PrivateOnly() {}
    }

    // Class with a public no‑arg constructor – should return false
    private static class PublicOnly {
        public PublicOnly() {}
    }

    // Class with both public and private constructors – should return false
    private static class MixedConstructorClass {
        public MixedConstructorClass() {}
        private MixedConstructorClass(int x) {}
    }

    @Test
    public void testAreAllConstructorsPrivate() {
        // Standard library class known to have only a private constructor
        assertTrue("Math should have all constructors private", ClassUtilities.areAllConstructorsPrivate(Math.class));

        // Custom class with only a private constructor
        assertTrue("PrivateOnly should have all constructors private", ClassUtilities.areAllConstructorsPrivate(PrivateOnly.class));

        // Custom class with a public constructor
        assertFalse("PublicOnly should not have all constructors private", ClassUtilities.areAllConstructorsPrivate(PublicOnly.class));

        // Custom class with mixed visibility constructors
        assertFalse("MixedConstructorClass should not have all constructors private", ClassUtilities.areAllConstructorsPrivate(MixedConstructorClass.class));
    }
}
