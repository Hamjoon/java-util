package com.cedarsoftware.util;

import com.cedarsoftware.util.DeepEquals;
import org.junit.Test;
import static org.junit.Assert.*;

public class DeepEquals_hasCustomHashCode_4_SDTest {

    @Test
    public void testHasCustomHashCode() {
        // Class that does NOT override hashCode()
        class NoOverride {}

        // Class that DOES override hashCode()
        class WithOverride {
            @Override
            public int hashCode() {
                return 42;
            }
        }

        // Verify that a class without its own hashCode returns false
        assertFalse("Expected false for class without custom hashCode()", 
                    DeepEquals.hasCustomHashCode(NoOverride.class));

        // Verify that a class with its own hashCode returns true
        assertTrue("Expected true for class with custom hashCode()", 
                   DeepEquals.hasCustomHashCode(WithOverride.class));

        // Verify that passing null throws IllegalArgumentException
        try {
            DeepEquals.hasCustomHashCode(null);
            fail("Expected IllegalArgumentException when class argument is null");
        } catch (IllegalArgumentException expected) {
            // success – exception was thrown as expected
        }
    }
}
