package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ClassUtilities_areAllConstructorsPrivate_7_SDTest {

    // Class with a single private constructor
    private static final class PrivateCtorClass {
        private PrivateCtorClass() {}
    }

    // Class with a public constructor
    public static class PublicCtorClass {
        public PublicCtorClass() {}
    }

    // Class with no explicit constructor (implicit public no‑arg constructor)
    public static class NoCtorClass {
        // no constructors declared
    }

    @Test
    public void testAreAllConstructorsPrivate() {
        // Positive case: all constructors are private
        assertTrue("PrivateCtorClass should report all constructors as private",
                ClassUtilities.areAllConstructorsPrivate(PrivateCtorClass.class));

        // Negative cases: at least one non‑private constructor
        assertFalse("PublicCtorClass should report constructors as not all private",
                ClassUtilities.areAllConstructorsPrivate(PublicCtorClass.class));

        assertFalse("NoCtorClass (implicit public constructor) should report constructors as not all private",
                ClassUtilities.areAllConstructorsPrivate(NoCtorClass.class));

        // Null argument should throw NullPointerException
        try {
            ClassUtilities.areAllConstructorsPrivate(null);
            fail("Expected NullPointerException when passing null");
        } catch (NullPointerException expected) {
            // expected exception
        }
    }
}
