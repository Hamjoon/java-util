package com.cedarsoftware.util;

import com.cedarsoftware.util.DeepEquals;
import org.junit.Test;
import static org.junit.Assert.*;

public class DeepEquals_hasCustomHashCode_6_SDTest {

    @Test
    public void testHasCustomHashCode() {
        // Standard library class that overrides hashCode()
        assertTrue("String should have a custom hashCode()", DeepEquals.hasCustomHashCode(String.class));

        // Object itself does not override hashCode()
        assertFalse("Object should not have a custom hashCode()", DeepEquals.hasCustomHashCode(Object.class));

        // Local class without overriding hashCode()
        class NoOverride {}
        assertFalse("NoOverride should not have a custom hashCode()", DeepEquals.hasCustomHashCode(NoOverride.class));

        // Local class that overrides hashCode()
        class WithOverride {
            @Override
            public int hashCode() {
                return 42;
            }
        }
        assertTrue("WithOverride should have a custom hashCode()", DeepEquals.hasCustomHashCode(WithOverride.class));

        // Verify that repeated calls (cached result) return the same value
        assertTrue("Repeated call for String should still be true", DeepEquals.hasCustomHashCode(String.class));
        assertFalse("Repeated call for Object should still be false", DeepEquals.hasCustomHashCode(Object.class));
    }
}
