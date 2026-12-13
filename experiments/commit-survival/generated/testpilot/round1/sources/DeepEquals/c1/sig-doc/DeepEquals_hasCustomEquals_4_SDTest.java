package com.cedarsoftware.util;

import com.cedarsoftware.util.DeepEquals;
import org.junit.Test;
import static org.junit.Assert.*;

public class DeepEquals_hasCustomEquals_4_SDTest {

    // Class that overrides Object.equals()
    static class WithEquals {
        @Override
        public boolean equals(Object o) {
            return this == o;
        }
    }

    // Class that does NOT override Object.equals()
    static class WithoutEquals {
        // No equals method
    }

    // Subclass that inherits the custom equals from WithEquals
    static class SubclassWithEquals extends WithEquals {
        // No additional equals
    }

    // Subclass that does NOT have a custom equals (inherits from Object)
    static class SubclassWithoutEquals extends WithoutEquals {
        // No additional equals
    }

    @Test
    public void testHasCustomEquals() {
        // Directly overridden equals
        assertTrue("WithEquals should be reported as having a custom equals",
                DeepEquals.hasCustomEquals(WithEquals.class));

        // No custom equals
        assertFalse("WithoutEquals should NOT be reported as having a custom equals",
                DeepEquals.hasCustomEquals(WithoutEquals.class));

        // Inherited custom equals should be detected
        assertTrue("SubclassWithEquals should be reported as having a custom equals (inherited)",
                DeepEquals.hasCustomEquals(SubclassWithEquals.class));

        // Inherited from Object (no custom equals) should not be reported
        assertFalse("SubclassWithoutEquals should NOT be reported as having a custom equals",
                DeepEquals.hasCustomEquals(SubclassWithoutEquals.class));

        // Object itself never has a custom equals
        assertFalse("Object.class should NOT be reported as having a custom equals",
                DeepEquals.hasCustomEquals(Object.class));

        // Re‑invoke to ensure caching does not change the result
        assertTrue("Repeated call for WithEquals should still be true (cache test)",
                DeepEquals.hasCustomEquals(WithEquals.class));
        assertFalse("Repeated call for WithoutEquals should still be false (cache test)",
                DeepEquals.hasCustomEquals(WithoutEquals.class));
    }
}
