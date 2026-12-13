package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ClassUtilities_areAllConstructorsPrivate_8_SBDUTest {

    // Class with a single private constructor
    private static final class PrivateCtor {
        private PrivateCtor() {}
    }

    // Class with an explicit public constructor (instead of relying on the implicit default)
    private static final class NoCtor {
        public NoCtor() {
            // explicit public default constructor
        }
    }

    // Class with both private and public constructors
    private static final class MixedCtor {
        private MixedCtor() {}
        public MixedCtor(int x) {}
    }

    @Test
    public void testAreAllConstructorsPrivate() {
        // Known JDK utility class with a private constructor
        assertTrue("Math should have all constructors private",
                ClassUtilities.areAllConstructorsPrivate(Math.class));

        // Our own class with only a private constructor
        assertTrue("PrivateCtor should report all constructors private",
                ClassUtilities.areAllConstructorsPrivate(PrivateCtor.class));

        // Class with an explicit public default constructor
        assertFalse("NoCtor should report not all constructors private",
                ClassUtilities.areAllConstructorsPrivate(NoCtor.class));

        // Class with mixed visibility constructors
        assertFalse("MixedCtor should report not all constructors private",
                ClassUtilities.areAllConstructorsPrivate(MixedCtor.class));

        // Null argument should throw NullPointerException
        try {
            ClassUtilities.areAllConstructorsPrivate(null);
            fail("Expected NullPointerException when passing null");
        } catch (NullPointerException expected) {
            // expected exception
        }
    }
}
