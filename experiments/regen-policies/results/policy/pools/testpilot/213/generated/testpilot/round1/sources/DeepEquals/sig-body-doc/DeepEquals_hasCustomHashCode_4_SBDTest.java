package com.cedarsoftware.util;

import com.cedarsoftware.util.DeepEquals;
import org.junit.Test;
import static org.junit.Assert.*;

public class DeepEquals_hasCustomHashCode_4_SBDTest {

    /** Class that does NOT override {@code hashCode()} */
    private static class NoOverride {}

    /** Class that overrides {@code hashCode()} */
    private static class WithOverride {
        @Override
        public int hashCode() {
            return 42;
        }
    }

    /** Abstract class that overrides {@code hashCode()} */
    private static abstract class AbstractWithOverride {
        @Override
        public int hashCode() {
            return 1;
        }
    }

    @Test
    public void testHasCustomHashCode() {
        // A class that inherits Object.hashCode() → should be false
        assertFalse(DeepEquals.hasCustomHashCode(NoOverride.class));

        // A concrete class that provides its own hashCode() → should be true
        assertTrue(DeepEquals.hasCustomHashCode(WithOverride.class));

        // An abstract class that declares its own hashCode() → should be true
        assertTrue(DeepEquals.hasCustomHashCode(AbstractWithOverride.class));

        // Passing null must result in IllegalArgumentException
        try {
            DeepEquals.hasCustomHashCode(null);
            fail("Expected IllegalArgumentException when class argument is null");
        } catch (IllegalArgumentException expected) {
            // expected path
        }
    }
}
