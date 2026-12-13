package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class DeepEquals_hasCustomHashCode_4_SBTest {

    // Class that does NOT override hashCode()
    static class NoOverride {
        // No hashCode implementation
    }

    // Class that DOES override hashCode()
    static class OverrideHash {
        @Override
        public int hashCode() {
            return 42;
        }
    }

    @Test
    public void testHasCustomHashCode() {
        // Object's own hashCode implementation – should be false
        assertFalse(DeepEquals.hasCustomHashCode(Object.class));

        // Standard library class that overrides hashCode – should be true
        assertTrue(DeepEquals.hasCustomHashCode(String.class));

        // Custom class without an override – should be false
        assertFalse(DeepEquals.hasCustomHashCode(NoOverride.class));

        // Custom class with an override – should be true
        assertTrue(DeepEquals.hasCustomHashCode(OverrideHash.class));
    }
}
