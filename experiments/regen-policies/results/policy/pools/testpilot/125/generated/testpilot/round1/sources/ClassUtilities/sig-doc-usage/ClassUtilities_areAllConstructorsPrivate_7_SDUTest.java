package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ClassUtilities_areAllConstructorsPrivate_7_SDUTest {

    // Class with only a private constructor
    private static final class PrivateOnly {
        private PrivateOnly() { }
    }

    // Class with an implicit public no‑arg constructor
    private static class PublicConstructor {
        // no explicit constructors → public default constructor
    }

    // Class with both private and public constructors
    private static class MixedConstructor {
        private MixedConstructor() { }
        public MixedConstructor(int x) { }
    }

    @Test
    public void testAreAllConstructorsPrivate() {
        // Positive case: all constructors are private
        assertTrue("PrivateOnly should have all constructors private",
                ClassUtilities.areAllConstructorsPrivate(PrivateOnly.class));

        // Negative case: class with a public default constructor
        assertFalse("PublicConstructor should not be reported as having all private constructors",
                ClassUtilities.areAllConstructorsPrivate(PublicConstructor.class));

        // Negative case: class with mixed visibility constructors
        assertFalse("MixedConstructor should not be reported as having all private constructors",
                ClassUtilities.areAllConstructorsPrivate(MixedConstructor.class));

        // Null argument should throw NullPointerException
        try {
            ClassUtilities.areAllConstructorsPrivate(null);
            fail("Expected NullPointerException when passing null");
        } catch (NullPointerException expected) {
            // expected exception
        }
    }
}
