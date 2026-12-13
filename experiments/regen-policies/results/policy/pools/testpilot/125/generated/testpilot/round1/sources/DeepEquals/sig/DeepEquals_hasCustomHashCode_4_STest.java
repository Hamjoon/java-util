package com.cedarsoftware.util;

import com.cedarsoftware.util.DeepEquals;
import org.junit.Test;
import static org.junit.Assert.*;

public class DeepEquals_hasCustomHashCode_4_STest {

    // Class with no hashCode override
    static class NoOverride {
        // no hashCode method
    }

    // Class that overrides hashCode
    static class OverrideHash {
        @Override
        public int hashCode() {
            return 42;
        }
    }

    // Subclass that inherits the custom hashCode from OverrideHash
    static class SubOverride extends OverrideHash {
        // inherits hashCode()
    }

    // Subclass that does not have a custom hashCode (inherits from Object)
    static class SubNoOverride extends NoOverride {
        // inherits no hashCode()
    }

    @Test
    public void testHasCustomHashCode() {
        // Directly declared custom hashCode
        assertTrue("OverrideHash should report a custom hashCode", DeepEquals.hasCustomHashCode(OverrideHash.class));

        // No custom hashCode declared
        assertFalse("NoOverride should not report a custom hashCode", DeepEquals.hasCustomHashCode(NoOverride.class));

        // Inherited custom hashCode should be detected
        assertTrue("SubOverride should report a custom hashCode inherited from its superclass", DeepEquals.hasCustomHashCode(SubOverride.class));

        // Inherited without custom hashCode should not be detected
        assertFalse("SubNoOverride should not report a custom hashCode", DeepEquals.hasCustomHashCode(SubNoOverride.class));

        // Standard library class that overrides hashCode (e.g., java.lang.Integer)
        assertTrue("Integer should report a custom hashCode", DeepEquals.hasCustomHashCode(Integer.class));
    }
}
