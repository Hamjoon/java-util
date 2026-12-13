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
public class ClassUtilities_areAllConstructorsPrivate_7_SUTest {

    // A utility class with only a private no‑arg constructor.
    private static final class PrivateCtorClass {
        private PrivateCtorClass() { }
    }

    // A class that has both a public and a private constructor.
    private static class MixedCtorClass {
        public MixedCtorClass() { }
        private MixedCtorClass(int ignored) { }
    }

    @Test
    public void testAreAllConstructorsPrivate() {
        // Standard JDK utility class – all constructors are private.
        assertTrue("Math should have all constructors private",
                ClassUtilities.areAllConstructorsPrivate(Math.class));

        // Regular class with public constructors – should be false.
        assertFalse("String should not have all constructors private",
                ClassUtilities.areAllConstructorsPrivate(String.class));

        // Our own class with only a private constructor – should be true.
        assertTrue("PrivateCtorClass should have all constructors private",
                ClassUtilities.areAllConstructorsPrivate(PrivateCtorClass.class));

        // Our own class with mixed visibility – should be false.
        assertFalse("MixedCtorClass should not have all constructors private",
                ClassUtilities.areAllConstructorsPrivate(MixedCtorClass.class));

        // A class with no explicit constructors (implicit public default) – should be false.
        assertFalse("Object should not have all constructors private",
                ClassUtilities.areAllConstructorsPrivate(Object.class));
    }
}
