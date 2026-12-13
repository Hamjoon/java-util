package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.ExceptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link ClassUtilities#areAllConstructorsPrivate(Class)}.
 */
public class ClassUtilities_areAllConstructorsPrivate_7_SBDTest {

    /** Simple class that only has a private constructor. */
    private static final class PrivateCtorClass {
        private PrivateCtorClass() { /* no‑op */ }
    }

    @Test
    public void testAreAllConstructorsPrivate() {
        // Positive case – all constructors are private.
        assertTrue("PrivateCtorClass should report all constructors as private",
                ClassUtilities.areAllConstructorsPrivate(PrivateCtorClass.class));

        // Negative case – String has a public constructor.
        assertFalse("String should report not all constructors as private",
                ClassUtilities.areAllConstructorsPrivate(String.class));

        // Null argument – should throw NullPointerException.
        try {
            ClassUtilities.areAllConstructorsPrivate(null);
            fail("Expected NullPointerException when passing null");
        } catch (NullPointerException expected) {
            // expected path
        }
    }
}
