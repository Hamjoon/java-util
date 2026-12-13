package com.cedarsoftware.util;

import com.cedarsoftware.util.DeepEquals;
import org.junit.Test;
import static org.junit.Assert.*;

public class DeepEquals_hasCustomEquals_4_STest {

    // Class without a custom equals implementation
    static class NoEquals {
        int value;
        NoEquals(int value) { this.value = value; }
    }

    // Class that overrides equals
    static class CustomEquals {
        int value;
        CustomEquals(int value) { this.value = value; }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (o == null || getClass() != o.getClass()) return false;
            CustomEquals that = (CustomEquals) o;
            return value == that.value;
        }
    }

    // Subclass that inherits the custom equals from its parent
    static class SubCustomEquals extends CustomEquals {
        SubCustomEquals(int value) { super(value); }
    }

    @Test
    public void testHasCustomEquals() {
        // No custom equals → should be false
        assertFalse("Class without custom equals should return false",
                DeepEquals.hasCustomEquals(NoEquals.class));

        // Directly overridden equals → should be true
        assertTrue("Class with custom equals should return true",
                DeepEquals.hasCustomEquals(CustomEquals.class));

        // Inherited custom equals → should also be true
        assertTrue("Subclass inheriting custom equals should return true",
                DeepEquals.hasCustomEquals(SubCustomEquals.class));
    }
}
