package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class DeepEquals_hasCustomHashCode_6_SBTest {

    // Class that does NOT override hashCode()
    static class NoHashOverride {
        // no hashCode method
    }

    // Class that DOES override hashCode()
    static class OverrideHash {
        @Override
        public int hashCode() {
            return 42;
        }
    }

    // Subclass of NoHashOverride – still does NOT override hashCode()
    static class SubNoOverride extends NoHashOverride {
        // no hashCode method
    }

    // Subclass that overrides hashCode()
    static class SubOverride extends NoHashOverride {
        @Override
        public int hashCode() {
            return 99;
        }
    }

    @Test
    public void testHasCustomHashCode() {
        // 1. Direct class without custom hashCode -> false
        assertFalse("NoHashOverride should not have a custom hashCode",
                DeepEquals.hasCustomHashCode(NoHashOverride.class));

        // 2. Direct class with custom hashCode -> true
        assertTrue("OverrideHash should have a custom hashCode",
                DeepEquals.hasCustomHashCode(OverrideHash.class));

        // 3. Subclass that does not override -> false (inherits Object's hashCode)
        assertFalse("SubNoOverride should not have a custom hashCode",
                DeepEquals.hasCustomHashCode(SubNoOverride.class));

        // 4. Subclass that overrides -> true
        assertTrue("SubOverride should have a custom hashCode",
                DeepEquals.hasCustomHashCode(SubOverride.class));

        // 5. Standard library class that overrides hashCode (String) -> true
        assertTrue("String should have a custom hashCode",
                DeepEquals.hasCustomHashCode(String.class));

        // 6. Verify caching does not change result on subsequent calls
        // (Calling again should return the same values)
        assertFalse(DeepEquals.hasCustomHashCode(NoHashOverride.class));
        assertTrue(DeepEquals.hasCustomHashCode(OverrideHash.class));
        assertFalse(DeepEquals.hasCustomHashCode(SubNoOverride.class));
        assertTrue(DeepEquals.hasCustomHashCode(SubOverride.class));
        assertTrue(DeepEquals.hasCustomHashCode(String.class));
    }
}
