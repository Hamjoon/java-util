package com.cedarsoftware.util;

import com.cedarsoftware.util.DeepEquals;
import org.junit.Test;
import static org.junit.Assert.*;

public class DeepEquals_hasCustomHashCode_6_SBDTest {

    // Class without its own hashCode implementation (inherits Object.hashCode)
    static class NoHashOverride {
    }

    // Class that overrides hashCode
    static class WithHashOverride {
        @Override
        public int hashCode() {
            return 42;
        }
    }

    // Subclass that does NOT override hashCode but inherits it from a superclass that does
    static class SubclassInheritsHash extends WithHashOverride {
    }

    // Subclass that does NOT override hashCode and inherits from a class that also doesn't
    static class SubclassNoHash extends NoHashOverride {
    }

    @Test
    public void testHasCustomHashCode() {
        // Direct checks
        assertFalse("NoHashOverride should not have a custom hashCode", DeepEquals.hasCustomHashCode(NoHashOverride.class));
        assertTrue("WithHashOverride should have a custom hashCode", DeepEquals.hasCustomHashCode(WithHashOverride.class));

        // Inheritance checks
        assertTrue("SubclassInheritsHash should report a custom hashCode (inherited)", DeepEquals.hasCustomHashCode(SubclassInheritsHash.class));
        assertFalse("SubclassNoHash should not have a custom hashCode", DeepEquals.hasCustomHashCode(SubclassNoHash.class));

        // Re‑invoke to ensure cached results are consistent
        assertFalse("Repeated call for NoHashOverride should still be false", DeepEquals.hasCustomHashCode(NoHashOverride.class));
        assertTrue("Repeated call for WithHashOverride should still be true", DeepEquals.hasCustomHashCode(WithHashOverride.class));
    }
}
