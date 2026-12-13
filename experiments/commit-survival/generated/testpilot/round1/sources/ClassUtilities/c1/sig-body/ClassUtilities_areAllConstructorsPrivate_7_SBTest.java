package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link ClassUtilities#areAllConstructorsPrivate(Class)}.
 */
public class ClassUtilities_areAllConstructorsPrivate_7_SBTest {

    // A class that only has private constructors.
    private static final class PrivateOnly {
        private PrivateOnly() { }
        private PrivateOnly(int x) { }
    }

    // A class that has at least one non‑private constructor.
    private static final class MixedVisibility {
        public MixedVisibility() { }
        private MixedVisibility(String s) { }
    }

    @Test
    public void testAreAllConstructorsPrivate() {
        // Positive case – all constructors are private.
        assertTrue("All constructors should be private for PrivateOnly",
                ClassUtilities.areAllConstructorsPrivate(PrivateOnly.class));

        // Negative case – there is a public constructor.
        assertFalse("Not all constructors are private for MixedVisibility",
                ClassUtilities.areAllConstructorsPrivate(MixedVisibility.class));

        // Also verify using Hamcrest for demonstration.
        assertThat("Hamcrest check for PrivateOnly",
                ClassUtilities.areAllConstructorsPrivate(PrivateOnly.class), Matchers.is(true));
        assertThat("Hamcrest check for MixedVisibility",
                ClassUtilities.areAllConstructorsPrivate(MixedVisibility.class), Matchers.is(false));
    }
}
