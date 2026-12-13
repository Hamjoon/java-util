package com.cedarsoftware.util;

import com.cedarsoftware.util.DeepEquals;
import org.junit.Test;
import static org.junit.Assert.*;

public class DeepEquals_hasCustomEquals_4_SBTest {

    // A class that does NOT override equals()
    static class NoEquals {
        int value;
        NoEquals(int v) { this.value = v; }
    }

    // A class that overrides equals()
    static class WithEquals {
        int id;
        WithEquals(int id) { this.id = id; }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof WithEquals)) return false;
            return ((WithEquals) o).id == this.id;
        }
    }

    // Subclass of WithEquals that does NOT override equals()
    static class SubWithEquals extends WithEquals {
        SubWithEquals(int id) { super(id); }
    }

    @Test
    public void testHasCustomEquals() {
        // Object itself has no custom equals (it uses the default from java.lang.Object)
        assertFalse("Object should not have a custom equals", DeepEquals.hasCustomEquals(Object.class));

        // Plain class without an equals override should return false
        assertFalse("NoEquals should not have a custom equals", DeepEquals.hasCustomEquals(NoEquals.class));

        // Class that overrides equals should return true
        assertTrue("WithEquals should have a custom equals", DeepEquals.hasCustomEquals(WithEquals.class));

        // Subclass that inherits the custom equals should also return true
        assertTrue("SubWithEquals should inherit a custom equals", DeepEquals.hasCustomEquals(SubWithEquals.class));

        // Verify caching works: second call should return the same result without recomputation
        assertTrue("Second call for WithEquals should still be true (cached)", DeepEquals.hasCustomEquals(WithEquals.class));
        assertFalse("Second call for NoEquals should still be false (cached)", DeepEquals.hasCustomEquals(NoEquals.class));
    }
}
