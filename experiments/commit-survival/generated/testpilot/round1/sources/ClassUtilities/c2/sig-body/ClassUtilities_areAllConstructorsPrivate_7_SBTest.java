package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ClassUtilities_areAllConstructorsPrivate_7_SBTest {

    // Class with only private constructors
    private static class PrivateOnly {
        private PrivateOnly() {}
        private PrivateOnly(int i) {}
    }

    // Class with a public constructor
    public static class PublicConstructor {
        public PublicConstructor() {}
    }

    @Test
    public void testAreAllConstructorsPrivate() {
        // The utility should report true for a class whose every constructor is private
        assertTrue("All constructors should be private for PrivateOnly",
                ClassUtilities.areAllConstructorsPrivate(PrivateOnly.class));

        // The utility should report false for a class that has at least one non‑private constructor
        assertFalse("Not all constructors are private for PublicConstructor",
                ClassUtilities.areAllConstructorsPrivate(PublicConstructor.class));
    }
}
