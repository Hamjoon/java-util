package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ClassUtilities_areAllConstructorsPrivate_7_SBTest {

    // Class with only a private constructor
    private static class PrivateOnly {
        private PrivateOnly() { }
    }

    // Class with a public constructor
    public static class PublicCtor {
        public PublicCtor() { }
    }

    @Test
    public void testAreAllConstructorsPrivate() {
        // The utility should report true for a class whose only constructor is private
        assertTrue("All constructors should be private for PrivateOnly",
                ClassUtilities.areAllConstructorsPrivate(PrivateOnly.class));

        // The utility should report false for a class that has a public constructor
        assertFalse("Not all constructors are private for PublicCtor",
                ClassUtilities.areAllConstructorsPrivate(PublicCtor.class));
    }
}
