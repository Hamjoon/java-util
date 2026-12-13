package com.cedarsoftware.util;

import com.cedarsoftware.util.DeepEquals;
import org.junit.Test;
import static org.junit.Assert.*;

public class DeepEquals_hasCustomHashCode_4_SBTest {

    // Class that overrides hashCode()
    private static class OverrideHash {
        @Override
        public int hashCode() {
            return 42;
        }
    }

    // Class that does NOT override hashCode()
    private static class NoOverrideHash {
        // No hashCode implementation – inherits from Object
    }

    @Test
    public void testHasCustomHashCode() {
        // Positive case – class overrides hashCode()
        assertTrue("OverrideHash should be reported as having a custom hashCode",
                DeepEquals.hasCustomHashCode(OverrideHash.class));

        // Negative case – class does not override hashCode()
        assertFalse("NoOverrideHash should be reported as NOT having a custom hashCode",
                DeepEquals.hasCustomHashCode(NoOverrideHash.class));

        // Standard library class that overrides hashCode()
        assertTrue("java.lang.String overrides hashCode()", 
                DeepEquals.hasCustomHashCode(String.class));

        // Array class (no custom hashCode)
        assertFalse("int[] does not override hashCode()", 
                DeepEquals.hasCustomHashCode(int[].class));
    }
}
