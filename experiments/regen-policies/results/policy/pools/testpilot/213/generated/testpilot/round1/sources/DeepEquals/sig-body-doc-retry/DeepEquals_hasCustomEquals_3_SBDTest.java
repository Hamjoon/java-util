package com.cedarsoftware.util;

import com.cedarsoftware.util.DeepEquals;
import org.junit.Test;
import static org.junit.Assert.*;

public class DeepEquals_hasCustomEquals_3_SBDTest {

    // Class that does NOT override equals (inherits directly from Object)
    public static class NoEquals {
    }

    // Class that overrides equals
    public static class WithEquals {
        @Override
        public boolean equals(Object obj) {
            return this == obj;
        }
    }

    // Subclass that inherits the custom equals from WithEquals
    public static class SubWithEquals extends WithEquals {
    }

    // Subclass that inherits from NoEquals (still no custom equals)
    public static class SubNoEquals extends NoEquals {
    }

    @Test
    public void testHasCustomEquals() {
        // Direct cases
        assertFalse("Class without custom equals should return false",
                DeepEquals.hasCustomEquals(NoEquals.class));
        assertTrue("Class with custom equals should return true",
                DeepEquals.hasCustomEquals(WithEquals.class));

        // Inherited cases
        assertTrue("Subclass inheriting custom equals should return true",
                DeepEquals.hasCustomEquals(SubWithEquals.class));
        assertFalse("Subclass inheriting only Object.equals should return false",
                DeepEquals.hasCustomEquals(SubNoEquals.class));

        // Null argument should throw IllegalArgumentException (as per DeepEquals contract)
        try {
            DeepEquals.hasCustomEquals(null);
            fail("Expected IllegalArgumentException when passing null");
        } catch (IllegalArgumentException expected) {
            // expected path
        }
    }
}
