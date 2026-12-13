package com.cedarsoftware.util;

import com.cedarsoftware.util.DeepEquals;
import org.junit.Test;
import static org.junit.Assert.*;

public class DeepEquals_hasCustomEquals_4_SDTest {

    // Class without its own equals implementation (inherits Object.equals)
    public static class NoEquals {
    }

    // Class that overrides equals
    public static class WithEquals {
        @Override
        public boolean equals(Object obj) {
            return this == obj;
        }
    }

    // Subclass that inherits the custom equals from its parent
    public static class SubWithEquals extends WithEquals {
    }

    @Test
    public void testHasCustomEquals() {
        // Direct check – no custom equals
        assertFalse("NoEquals should not have a custom equals", DeepEquals.hasCustomEquals(NoEquals.class));

        // Direct check – custom equals present
        assertTrue("WithEquals should have a custom equals", DeepEquals.hasCustomEquals(WithEquals.class));

        // Inherited custom equals should also be detected
        assertTrue("SubWithEquals should inherit a custom equals", DeepEquals.hasCustomEquals(SubWithEquals.class));

        // Call again to ensure the caching mechanism does not alter the result
        assertFalse("Cached result for NoEquals should still be false", DeepEquals.hasCustomEquals(NoEquals.class));
        assertTrue("Cached result for WithEquals should still be true", DeepEquals.hasCustomEquals(WithEquals.class));
        assertTrue("Cached result for SubWithEquals should still be true", DeepEquals.hasCustomEquals(SubWithEquals.class));
    }
}
