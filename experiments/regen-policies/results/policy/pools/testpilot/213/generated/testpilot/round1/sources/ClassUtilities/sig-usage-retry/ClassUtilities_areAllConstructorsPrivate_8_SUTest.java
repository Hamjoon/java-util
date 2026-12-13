package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ClassUtilities_areAllConstructorsPrivate_8_SUTest {

    // Class with a single private no‑arg constructor
    private static class PrivateConstructorClass {
        private PrivateConstructorClass() { }
    }

    // Class with both a public and a private constructor
    private static class MixedConstructorClass {
        public MixedConstructorClass() { }
        private MixedConstructorClass(int ignored) { }
    }

    // Class with no explicit constructors (implicit public no‑arg constructor)
    private static class NoConstructorClass {
        // no constructors declared
    }

    @Test
    public void testAreAllConstructorsPrivate() {
        // True cases
        assertTrue("All constructors should be private for PrivateConstructorClass",
                ClassUtilities.areAllConstructorsPrivate(PrivateConstructorClass.class));
        assertTrue("All constructors should be private for java.lang.Math (utility class)",
                ClassUtilities.areAllConstructorsPrivate(Math.class));
        // The utility treats a class with no declared constructors as having “no constructors”,
        // which satisfies the “all constructors are private” condition.
        assertTrue("NoConstructorClass has no declared constructors, should be considered all private",
                ClassUtilities.areAllConstructorsPrivate(NoConstructorClass.class));

        // False cases
        assertFalse("MixedConstructorClass has a public constructor, should return false",
                ClassUtilities.areAllConstructorsPrivate(MixedConstructorClass.class));
    }
}
