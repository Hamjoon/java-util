package com.cedarsoftware.util;

import com.cedarsoftware.util.DeepEquals;
import org.junit.Test;
import static org.junit.Assert.*;

public class DeepEquals_hasCustomEquals_4_SBDTest {

    // A class that does NOT override equals()
    static class NoEquals {
        int value;
        NoEquals(int v) { this.value = v; }
    }

    // A class that overrides equals()
    static class WithEquals {
        int value;
        WithEquals(int v) { this.value = v; }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof WithEquals)) return false;
            return ((WithEquals) o).value == this.value;
        }
    }

    // Subclass of WithEquals – inherits the custom equals()
    static class SubWithEquals extends WithEquals {
        SubWithEquals(int v) { super(v); }
    }

    // Subclass of NoEquals – does NOT override equals()
    static class SubNoEquals extends NoEquals {
        SubNoEquals(int v) { super(v); }
    }

    @Test
    public void testHasCustomEquals() {
        // Object itself has no custom equals (its own implementation is the default)
        assertFalse(DeepEquals.hasCustomEquals(Object.class));

        // Plain class without an equals override
        assertFalse(DeepEquals.hasCustomEquals(NoEquals.class));

        // Class that defines its own equals()
        assertTrue(DeepEquals.hasCustomEquals(WithEquals.class));

        // Subclass that inherits the custom equals() from its superclass
        assertTrue(DeepEquals.hasCustomEquals(SubWithEquals.class));

        // Subclass that does not define its own equals() and its superclass also doesn't
        assertFalse(DeepEquals.hasCustomEquals(SubNoEquals.class));

        // Standard library classes that override equals()
        assertTrue(DeepEquals.hasCustomEquals(String.class));
        assertTrue(DeepEquals.hasCustomEquals(Integer.class));

        // Verify that repeated calls (cached result) return the same value
        assertTrue(DeepEquals.hasCustomEquals(WithEquals.class));
        assertFalse(DeepEquals.hasCustomEquals(NoEquals.class));
    }
}
