package com.cedarsoftware.util;

import com.cedarsoftware.util.DeepEquals;
import org.junit.Test;
import static org.junit.Assert.*;

public class DeepEquals_hasCustomHashCode_6_STest {

    // Class that does NOT override hashCode()
    private static class NoOverride {
        private int value;
        NoOverride(int v) { this.value = v; }
    }

    // Class that DOES override hashCode()
    private static class WithOverride {
        private int value;
        WithOverride(int v) { this.value = v; }

        @Override
        public int hashCode() {
            return value;
        }
    }

    @Test
    public void testHasCustomHashCode() {
        // Standard Object subclass – should report no custom hashCode
        assertFalse("NoOverride should not have a custom hashCode",
                DeepEquals.hasCustomHashCode(NoOverride.class));

        // Class that explicitly overrides hashCode – should be true
        assertTrue("WithOverride should have a custom hashCode",
                DeepEquals.hasCustomHashCode(WithOverride.class));

        // Core JDK class that overrides hashCode (String) – should be true
        assertTrue("String should have a custom hashCode",
                DeepEquals.hasCustomHashCode(String.class));

        // Primitive array type – cannot have a custom hashCode implementation
        assertFalse("int[] should not have a custom hashCode",
                DeepEquals.hasCustomHashCode(int[].class));

        // Interface – cannot have a concrete hashCode implementation
        assertFalse("Runnable should not have a custom hashCode",
                DeepEquals.hasCustomHashCode(Runnable.class));
    }
}
