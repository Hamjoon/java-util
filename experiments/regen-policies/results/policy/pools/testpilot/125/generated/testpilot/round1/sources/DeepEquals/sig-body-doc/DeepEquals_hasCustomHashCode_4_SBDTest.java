package com.cedarsoftware.util;

import com.cedarsoftware.util.DeepEquals;
import org.junit.Test;
import static org.junit.Assert.*;

public class DeepEquals_hasCustomHashCode_4_SBDTest {

    // Class without its own hashCode implementation
    static class NoOverride {
        // No hashCode override
    }

    // Class with a custom hashCode implementation
    static class WithOverride {
        @Override
        public int hashCode() {
            return 42;
        }
    }

    @Test
    public void testHasCustomHashCode() {
        // Null argument should cause IllegalArgumentException
        try {
            DeepEquals.hasCustomHashCode(null);
            fail("Expected IllegalArgumentException when class argument is null");
        } catch (IllegalArgumentException expected) {
            // expected path
        }

        // Object class does NOT have a custom hashCode
        assertFalse("Object should not have a custom hashCode",
                DeepEquals.hasCustomHashCode(Object.class));

        // Standard library class String overrides hashCode
        assertTrue("String should have a custom hashCode",
                DeepEquals.hasCustomHashCode(String.class));

        // Our own class without override should return false
        assertFalse("NoOverride should not have a custom hashCode",
                DeepEquals.hasCustomHashCode(NoOverride.class));

        // Our own class with override should return true
        assertTrue("WithOverride should have a custom hashCode",
                DeepEquals.hasCustomHashCode(WithOverride.class));
    }
}
