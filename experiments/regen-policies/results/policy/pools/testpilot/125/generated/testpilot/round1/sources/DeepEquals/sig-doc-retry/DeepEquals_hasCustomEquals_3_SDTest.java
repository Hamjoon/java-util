package com.cedarsoftware.util;

import com.cedarsoftware.util.DeepEquals;
import org.junit.Test;
import static org.junit.Assert.*;

public class DeepEquals_hasCustomEquals_3_SDTest {

    // A class that does NOT override equals(Object)
    static class NoEquals {
        int x;
        NoEquals(int x) { this.x = x; }
    }

    // A class that overrides equals(Object)
    static class WithEquals {
        int x;
        WithEquals(int x) { this.x = x; }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof WithEquals)) return false;
            WithEquals that = (WithEquals) o;
            return this.x == that.x;
        }

        @Override
        public int hashCode() {
            return Integer.hashCode(x);
        }
    }

    // Subclass that inherits the custom equals from its parent but does NOT declare its own
    static class SubclassWithoutOverride extends WithEquals {
        SubclassWithoutOverride(int x) { super(x); }
    }

    @Test
    public void testHasCustomEquals() {
        // Class without its own equals should return false
        assertFalse("NoEquals should not have a custom equals method",
                DeepEquals.hasCustomEquals(NoEquals.class));

        // Class that declares its own equals should return true
        assertTrue("WithEquals should have a custom equals method",
                DeepEquals.hasCustomEquals(WithEquals.class));

        // Subclass that inherits equals but does not declare it should return true
        // because DeepEquals.hasCustomEquals reports true when any custom equals is present in the hierarchy.
        assertTrue("SubclassWithoutOverride should be reported as having a custom equals method (inherited)",
                DeepEquals.hasCustomEquals(SubclassWithoutOverride.class));

        // Verify that passing null throws NullPointerException (as per contract)
        try {
            DeepEquals.hasCustomEquals(null);
            fail("Expected NullPointerException when class argument is null");
        } catch (NullPointerException expected) {
            // expected path
        }
    }
}
