package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.ExceptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class ClassUtilities_areAllConstructorsPrivate_8_SDTest {

    // Class with only private constructors
    private static final class PrivateOnly {
        private PrivateOnly() {}
        private PrivateOnly(int x) {}
    }

    // Class with a public no‑arg constructor
    public static final class PublicOnly {
        public PublicOnly() {}
    }

    // Class with mixed visibility constructors
    public static final class MixedVisibility {
        private MixedVisibility() {}
        public MixedVisibility(String s) {}
    }

    // Class with no explicit constructor (implicit public default)
    public static final class DefaultConstructor {
        // no constructors declared
    }

    @Test
    public void testAreAllConstructorsPrivate() {
        // All constructors are private → true
        assertTrue("PrivateOnly should have all constructors private",
                ClassUtilities.areAllConstructorsPrivate(PrivateOnly.class));

        // Public constructor present → false
        assertFalse("PublicOnly should not have all constructors private",
                ClassUtilities.areAllConstructorsPrivate(PublicOnly.class));

        // Mixed visibility → false
        assertFalse("MixedVisibility should not have all constructors private",
                ClassUtilities.areAllConstructorsPrivate(MixedVisibility.class));

        // Implicit public default constructor → false
        assertFalse("DefaultConstructor should not have all constructors private",
                ClassUtilities.areAllConstructorsPrivate(DefaultConstructor.class));

        // Null argument should throw NullPointerException
        try {
            ClassUtilities.areAllConstructorsPrivate(null);
            fail("Expected NullPointerException when passing null");
        } catch (NullPointerException expected) {
            // expected exception
        }
    }
}
