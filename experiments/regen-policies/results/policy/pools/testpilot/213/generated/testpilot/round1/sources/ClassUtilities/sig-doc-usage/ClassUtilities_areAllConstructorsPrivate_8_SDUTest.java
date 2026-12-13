package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ClassUtilities_areAllConstructorsPrivate_8_SDUTest {

    // Class with only a private constructor – should return true
    private static final class PrivateConstructorClass {
        private PrivateConstructorClass() {}
    }

    // Class with a public no‑arg constructor – should return false
    public static class PublicConstructorClass {
        public PublicConstructorClass() {}
    }

    // Class with both private and public constructors – should return false
    public static class MixedConstructorClass {
        private MixedConstructorClass() {}
        public MixedConstructorClass(int x) {}
    }

    @Test
    public void testAreAllConstructorsPrivate() {
        // true: all constructors are private
        assertTrue("All constructors are private, should return true",
                ClassUtilities.areAllConstructorsPrivate(PrivateConstructorClass.class));

        // false: public constructor present
        assertFalse("Public constructor present, should return false",
                ClassUtilities.areAllConstructorsPrivate(PublicConstructorClass.class));

        // false: mixed visibility constructors
        assertFalse("Mixed visibility constructors, should return false",
                ClassUtilities.areAllConstructorsPrivate(MixedConstructorClass.class));

        // null argument should throw NullPointerException
        try {
            ClassUtilities.areAllConstructorsPrivate(null);
            fail("Expected NullPointerException when class argument is null");
        } catch (NullPointerException expected) {
            // expected exception
        }
    }
}
