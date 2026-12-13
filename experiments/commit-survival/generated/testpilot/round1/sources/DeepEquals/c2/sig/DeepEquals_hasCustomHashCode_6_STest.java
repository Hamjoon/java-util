package com.cedarsoftware.util;

import com.cedarsoftware.util.DeepEquals;
import org.junit.Test;
import static org.junit.Assert.*;

public class DeepEquals_hasCustomHashCode_6_STest {

    // Class that does NOT override hashCode()
    static class NoOverride {
        // no hashCode implementation
    }

    // Class that overrides hashCode()
    static class OverrideHash {
        @Override
        public int hashCode() {
            return 12345;
        }
    }

    // Superclass that overrides hashCode()
    static class SuperWithHash {
        @Override
        public int hashCode() {
            return 999;
        }
    }

    // Subclass that inherits the custom hashCode from its superclass
    static class SubInheritsHash extends SuperWithHash {
        // no additional hashCode implementation
    }

    @Test
    public void testHasCustomHashCode() {
        // A plain class should not have a custom hashCode
        assertFalse("NoOverride should not have a custom hashCode",
                DeepEquals.hasCustomHashCode(NoOverride.class));

        // A class that explicitly overrides hashCode() should be reported as custom
        assertTrue("OverrideHash should have a custom hashCode",
                DeepEquals.hasCustomHashCode(OverrideHash.class));

        // A subclass that inherits a custom hashCode from its superclass should also be reported as custom
        assertTrue("SubInheritsHash should have a custom hashCode because its superclass defines one",
                DeepEquals.hasCustomHashCode(SubInheritsHash.class));

        // The Object class itself should not be considered to have a custom hashCode
        assertFalse("Object should not be reported as having a custom hashCode",
                DeepEquals.hasCustomHashCode(Object.class));
    }
}
