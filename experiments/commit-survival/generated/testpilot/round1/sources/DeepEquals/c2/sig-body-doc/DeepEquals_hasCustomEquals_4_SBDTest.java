package com.cedarsoftware.util;

import com.cedarsoftware.util.DeepEquals;
import org.junit.Test;
import static org.junit.Assert.*;

public class DeepEquals_hasCustomEquals_4_SBDTest {

    /** A simple class that does NOT override equals(). */
    public static class NoEquals {
        int value;
    }

    /** A class that overrides equals(). */
    public static class WithEquals {
        int value;

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof WithEquals)) return false;
            return value == ((WithEquals) o).value;
        }
    }

    /** Subclass that inherits the custom equals() from its parent. */
    public static class SubInheritsEquals extends WithEquals {
        // no additional equals implementation
    }

    /** Subclass that does not have a custom equals() anywhere in its hierarchy. */
    public static class SubNoEquals extends NoEquals {
        // no additional equals implementation
    }

    @Test
    public void testHasCustomEquals() {
        // Directly declared custom equals
        assertTrue("WithEquals should report a custom equals()", DeepEquals.hasCustomEquals(WithEquals.class));

        // Inherited custom equals from superclass
        assertTrue("SubInheritsEquals should report a custom equals() inherited from WithEquals",
                DeepEquals.hasCustomEquals(SubInheritsEquals.class));

        // No custom equals in the class hierarchy
        assertFalse("NoEquals should report no custom equals()", DeepEquals.hasCustomEquals(NoEquals.class));
        assertFalse("SubNoEquals should report no custom equals()", DeepEquals.hasCustomEquals(SubNoEquals.class));

        // Standard library class that overrides equals()
        assertTrue("String overrides equals()", DeepEquals.hasCustomEquals(String.class));

        // Verify that repeated calls return the same cached result (no exception, same boolean)
        assertTrue("Repeated call should still be true for WithEquals",
                DeepEquals.hasCustomEquals(WithEquals.class));
        assertFalse("Repeated call should still be false for NoEquals",
                DeepEquals.hasCustomEquals(NoEquals.class));
    }
}
