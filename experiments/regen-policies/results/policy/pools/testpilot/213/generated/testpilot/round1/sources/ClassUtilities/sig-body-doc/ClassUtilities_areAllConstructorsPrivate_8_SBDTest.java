package com.cedarsoftware.util;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import com.cedarsoftware.util.ClassUtilities;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.ExceptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class ClassUtilities_areAllConstructorsPrivate_8_SBDTest {

    // Utility class with only a private constructor
    private static final class PrivateCtorClass {
        private PrivateCtorClass() { }
    }

    // Class with a public constructor (and also a private one for completeness)
    private static final class MixedCtorClass {
        public MixedCtorClass() { }
        private MixedCtorClass(int ignored) { }
    }

    @Test
    public void testAreAllConstructorsPrivate() {
        // Positive case: all constructors are private
        assertTrue("All constructors should be private for PrivateCtorClass",
                ClassUtilities.areAllConstructorsPrivate(PrivateCtorClass.class));

        // Negative case: at least one constructor is not private
        assertFalse("Not all constructors are private for MixedCtorClass",
                ClassUtilities.areAllConstructorsPrivate(MixedCtorClass.class));

        // Null argument should throw NullPointerException
        try {
            ClassUtilities.areAllConstructorsPrivate(null);
            fail("Expected NullPointerException when passing null");
        } catch (NullPointerException expected) {
            // expected exception
        }
    }
}
