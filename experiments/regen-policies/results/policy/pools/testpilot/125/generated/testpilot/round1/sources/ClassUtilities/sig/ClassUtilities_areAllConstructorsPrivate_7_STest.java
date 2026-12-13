package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ClassUtilities_areAllConstructorsPrivate_7_STest {

    @Test
    public void testAreAllConstructorsPrivate() {
        // Class with a single private constructor → should be true
        assertTrue(ClassUtilities.areAllConstructorsPrivate(PrivateConstructorClass.class));

        // Class with a public no‑arg constructor → should be false
        assertFalse(ClassUtilities.areAllConstructorsPrivate(PublicConstructorClass.class));

        // Class with mixed visibility constructors → should be false
        assertFalse(ClassUtilities.areAllConstructorsPrivate(MixedConstructorClass.class));

        // Class with no explicit constructors (implicit public default) → should be false
        assertFalse(ClassUtilities.areAllConstructorsPrivate(DefaultPublicConstructorClass.class));
    }

    // Helper classes for the test

    /** Class that defines only a private constructor. */
    private static class PrivateConstructorClass {
        private PrivateConstructorClass() { }
    }

    /** Class that defines a public constructor. */
    public static class PublicConstructorClass {
        public PublicConstructorClass() { }
    }

    /** Class that defines both private and public constructors. */
    public static class MixedConstructorClass {
        private MixedConstructorClass() { }
        public MixedConstructorClass(int x) { }
    }

    /** Class with no explicit constructors – the compiler supplies a public default constructor. */
    static class DefaultPublicConstructorClass {
        // no constructors declared
    }
}
