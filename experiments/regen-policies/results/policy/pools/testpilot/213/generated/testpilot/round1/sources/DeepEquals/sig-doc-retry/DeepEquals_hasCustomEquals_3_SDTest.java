package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class DeepEquals_hasCustomEquals_3_SDTest {

    // A class that does NOT declare its own equals method (inherits from Object)
    private static class NoEquals {
        // no equals override
    }

    // A class that DOES declare its own equals method
    private static class WithEquals {
        @Override
        public boolean equals(Object obj) {
            return obj != null && obj.getClass() == this.getClass();
        }
    }

    @Test
    public void testHasCustomEquals() {
        // 1. Object itself has no custom equals
        assertFalse("Object should not have a custom equals", DeepEquals.hasCustomEquals(Object.class));

        // 2. Standard library class that overrides equals (e.g., String)
        assertTrue("String should have a custom equals", DeepEquals.hasCustomEquals(String.class));

        // 3. User‑defined class without an equals override
        assertFalse("NoEquals should not have a custom equals", DeepEquals.hasCustomEquals(NoEquals.class));

        // 4. User‑defined class with an equals override
        assertTrue("WithEquals should have a custom equals", DeepEquals.hasCustomEquals(WithEquals.class));

        // 5. Null argument should throw IllegalArgumentException (as per DeepEquals contract)
        try {
            DeepEquals.hasCustomEquals(null);
            fail("Expected IllegalArgumentException when passing null");
        } catch (IllegalArgumentException expected) {
            // expected path
        }
    }
}
