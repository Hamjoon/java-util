package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ClassUtilities_areAllConstructorsPrivate_7_SBDUTest {

    /** Utility class with a single private constructor. */
    private static final class PrivateCtorClass {
        private PrivateCtorClass() { }
    }

    /** Regular class with a public no‑arg constructor. */
    public static class PublicCtorClass {
        public PublicCtorClass() { }
    }

    @Test
    public void testAreAllConstructorsPrivate() {
        // Class with only private constructors should return true
        assertTrue("All constructors are private", ClassUtilities.areAllConstructorsPrivate(PrivateCtorClass.class));

        // Class with a public constructor should return false
        assertFalse("Not all constructors are private", ClassUtilities.areAllConstructorsPrivate(PublicCtorClass.class));

        // Passing null must throw NullPointerException
        try {
            ClassUtilities.areAllConstructorsPrivate(null);
            fail("Expected NullPointerException when class argument is null");
        } catch (NullPointerException expected) {
            // expected path
        }
    }
}
