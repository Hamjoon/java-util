package com.cedarsoftware.util;

import com.cedarsoftware.util.DeepEquals;
import org.junit.Test;
import static org.junit.Assert.*;

public class DeepEquals_hasCustomHashCode_4_SDTest {

    // A class that does NOT override hashCode()
    private static class NoOverride {
        // No hashCode implementation
    }

    // A class that DOES override hashCode()
    private static class OverrideHash {
        @Override
        public int hashCode() {
            return 42;
        }
    }

    @Test
    public void testHasCustomHashCode() {
        // Class without a custom hashCode should return false
        assertFalse("Expected false for class without custom hashCode",
                DeepEquals.hasCustomHashCode(NoOverride.class));

        // Class with a custom hashCode should return true
        assertTrue("Expected true for class with custom hashCode",
                DeepEquals.hasCustomHashCode(OverrideHash.class));

        // Passing null should throw IllegalArgumentException
        try {
            DeepEquals.hasCustomHashCode(null);
            fail("Expected IllegalArgumentException when class argument is null");
        } catch (IllegalArgumentException expected) {
            // expected exception
        }
    }
}
