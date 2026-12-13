package com.cedarsoftware.util;

import com.cedarsoftware.util.DeepEquals;
import org.junit.Test;
import static org.junit.Assert.*;

public class DeepEquals_hasCustomHashCode_6_SDTest {

    // Class without its own hashCode implementation
    public static class NoHashOverride {
        // no hashCode override
    }

    // Class that overrides hashCode directly
    public static class WithHashOverride {
        @Override
        public int hashCode() {
            return 42;
        }
    }

    // Superclass that overrides hashCode
    public static class BaseWithHash {
        @Override
        public int hashCode() {
            return 1;
        }
    }

    // Subclass that inherits the custom hashCode from BaseWithHash
    public static class Derived extends BaseWithHash {
        // no additional hashCode implementation
    }

    @Test
    public void testHasCustomHashCode() {
        // Object does not have a custom hashCode (its own implementation is the default)
        assertFalse(DeepEquals.hasCustomHashCode(Object.class));

        // java.lang.String overrides hashCode
        assertTrue(DeepEquals.hasCustomHashCode(String.class));

        // Custom class without an override should return false
        assertFalse(DeepEquals.hasCustomHashCode(NoHashOverride.class));

        // Custom class with an override should return true
        assertTrue(DeepEquals.hasCustomHashCode(WithHashOverride.class));

        // Subclass inheriting a custom hashCode should also return true
        assertTrue(DeepEquals.hasCustomHashCode(Derived.class));

        // Re‑invoke to ensure the cached result does not change the outcome
        assertTrue(DeepEquals.hasCustomHashCode(Derived.class));
    }
}
