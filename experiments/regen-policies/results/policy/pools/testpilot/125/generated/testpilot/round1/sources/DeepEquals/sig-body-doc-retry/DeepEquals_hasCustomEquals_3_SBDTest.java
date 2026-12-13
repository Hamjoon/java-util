package com.cedarsoftware.util;

import com.cedarsoftware.util.DeepEquals;
import org.junit.Test;
import static org.junit.Assert.*;

public class DeepEquals_hasCustomEquals_3_SBDTest {

    // Class that does NOT override equals(Object)
    static class NoEquals {
        int value;
    }

    // Class that DOES override equals(Object)
    static class WithEquals {
        int value;

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof WithEquals)) return false;
            WithEquals that = (WithEquals) o;
            return this.value == that.value;
        }
    }

    @Test
    public void testHasCustomEquals() {
        // No custom equals → false
        assertFalse(DeepEquals.hasCustomEquals(NoEquals.class));

        // Custom equals declared directly → true
        assertTrue(DeepEquals.hasCustomEquals(WithEquals.class));

        // Subclass inherits custom equals → true (declaring class is WithEquals, not Object)
        class SubWithEquals extends WithEquals {}
        assertTrue(DeepEquals.hasCustomEquals(SubWithEquals.class));

        // Passing null should result in IllegalArgumentException as per DeepEquals contract
        try {
            DeepEquals.hasCustomEquals(null);
            fail("Expected IllegalArgumentException when class argument is null");
        } catch (IllegalArgumentException expected) {
            // expected behavior
        }
    }
}
