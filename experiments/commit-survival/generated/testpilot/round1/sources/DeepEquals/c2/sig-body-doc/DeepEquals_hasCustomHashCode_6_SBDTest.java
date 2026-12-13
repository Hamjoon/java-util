package com.cedarsoftware.util;

import com.cedarsoftware.util.DeepEquals;
import org.junit.Test;
import static org.junit.Assert.*;

public class DeepEquals_hasCustomHashCode_6_SBDTest {

    // Class without its own hashCode implementation
    static class WithoutCustomHash {
        // No hashCode override
    }

    // Class that overrides hashCode
    static class WithCustomHash {
        @Override
        public int hashCode() {
            return 42;
        }
    }

    // Subclass that inherits the hashCode from WithCustomHash
    static class SubClassInheritingCustomHash extends WithCustomHash {
        // No additional hashCode implementation
    }

    @Test
    public void testHasCustomHashCode() {
        // Directly overridden hashCode should be detected
        assertTrue(DeepEquals.hasCustomHashCode(WithCustomHash.class));

        // No hashCode override in the hierarchy should return false
        assertFalse(DeepEquals.hasCustomHashCode(WithoutCustomHash.class));

        // Inherited hashCode (declared in a superclass) should be detected as custom
        assertTrue(DeepEquals.hasCustomHashCode(SubClassInheritingCustomHash.class));

        // Re‑invoke to ensure cached results do not change the outcome
        assertTrue(DeepEquals.hasCustomHashCode(WithCustomHash.class));
        assertFalse(DeepEquals.hasCustomHashCode(WithoutCustomHash.class));
        assertTrue(DeepEquals.hasCustomHashCode(SubClassInheritingCustomHash.class));
    }
}
