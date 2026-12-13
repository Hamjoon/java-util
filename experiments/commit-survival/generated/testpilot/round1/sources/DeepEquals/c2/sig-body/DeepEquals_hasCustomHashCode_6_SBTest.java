package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class DeepEquals_hasCustomHashCode_6_SBTest {

    // A class that does NOT override hashCode()
    static class NoHashOverride {
    }

    // A class that overrides hashCode()
    static class WithHashOverride {
        @Override
        public int hashCode() {
            return 42;
        }
    }

    // Subclass of a class that overrides hashCode()
    static class SubWithHashOverride extends WithHashOverride {
    }

    @Test
    public void testHasCustomHashCode() {
        // Object itself has no custom hashCode
        assertFalse(DeepEquals.hasCustomHashCode(Object.class));

        // java.lang.String overrides hashCode, should be true
        assertTrue(DeepEquals.hasCustomHashCode(String.class));

        // Our own class without hashCode override should be false
        assertFalse(DeepEquals.hasCustomHashCode(NoHashOverride.class));

        // Class that overrides hashCode should be true
        assertTrue(DeepEquals.hasCustomHashCode(WithHashOverride.class));

        // Subclass should inherit the custom hashCode detection (true)
        assertTrue(DeepEquals.hasCustomHashCode(SubWithHashOverride.class));

        // Call again to ensure cached result does not change the outcome
        assertFalse(DeepEquals.hasCustomHashCode(Object.class));
        assertTrue(DeepEquals.hasCustomHashCode(String.class));
        assertFalse(DeepEquals.hasCustomHashCode(NoHashOverride.class));
        assertTrue(DeepEquals.hasCustomHashCode(WithHashOverride.class));
        assertTrue(DeepEquals.hasCustomHashCode(SubWithHashOverride.class));
    }
}
