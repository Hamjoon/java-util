package com.cedarsoftware.util;

import com.cedarsoftware.util.DeepEquals;
import org.junit.Test;
import static org.junit.Assert.*;

public class DeepEquals_hasCustomEquals_3_STest {

    // A class that does NOT override equals(Object)
    public static class NoEquals {
        int value;
        NoEquals(int v) { this.value = v; }
    }

    // A class that DOES override equals(Object)
    public static class WithEquals {
        int value;
        WithEquals(int v) { this.value = v; }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (o == null || getClass() != o.getClass()) return false;
            WithEquals that = (WithEquals) o;
            return this.value == that.value;
        }

        @Override
        public int hashCode() {
            return Integer.hashCode(value);
        }
    }

    // Subclass that inherits the custom equals from its superclass
    public static class SubWithEquals extends WithEquals {
        SubWithEquals(int v) { super(v); }
    }

    @Test
    public void testHasCustomEquals() {
        // Class without a custom equals should return false
        assertFalse("No custom equals expected for NoEquals", DeepEquals.hasCustomEquals(NoEquals.class));

        // Class with its own equals implementation should return true
        assertTrue("Custom equals expected for WithEquals", DeepEquals.hasCustomEquals(WithEquals.class));

        // Subclass inheriting a custom equals should also be reported as having a custom equals
        assertTrue("Custom equals expected for SubWithEquals (inherits from WithEquals)", DeepEquals.hasCustomEquals(SubWithEquals.class));

        // Standard library class that overrides equals (e.g., Integer) should be reported as having a custom equals
        assertTrue("Custom equals expected for java.lang.Integer", DeepEquals.hasCustomEquals(Integer.class));
    }
}
