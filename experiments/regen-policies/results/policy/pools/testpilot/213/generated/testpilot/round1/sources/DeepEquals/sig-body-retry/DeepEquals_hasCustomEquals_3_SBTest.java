package com.cedarsoftware.util;

import com.cedarsoftware.util.DeepEquals;
import org.junit.Test;
import static org.junit.Assert.*;

public class DeepEquals_hasCustomEquals_3_SBTest {

    // Class that does NOT override equals (inherits from Object)
    static class NoEquals {
        // no equals method
    }

    // Class that overrides equals
    static class CustomEquals {
        @Override
        public boolean equals(Object o) {
            return this == o;
        }
    }

    // Subclass that inherits the custom equals from its parent
    static class SubCustomEquals extends CustomEquals {
        // no additional equals implementation
    }

    @Test
    public void testHasCustomEquals() {
        // Class without a custom equals should return false
        assertFalse("NoEquals should not have a custom equals",
                DeepEquals.hasCustomEquals(NoEquals.class));

        // Class with its own equals implementation should return true
        assertTrue("CustomEquals should have a custom equals",
                DeepEquals.hasCustomEquals(CustomEquals.class));

        // Subclass inheriting a custom equals should also return true
        assertTrue("SubCustomEquals should have a custom equals (inherited)",
                DeepEquals.hasCustomEquals(SubCustomEquals.class));

        // Null argument should throw IllegalArgumentException (as per DeepEquals implementation)
        try {
            DeepEquals.hasCustomEquals(null);
            fail("Calling hasCustomEquals(null) should throw IllegalArgumentException");
        } catch (IllegalArgumentException expected) {
            // expected path
        }
    }
}
