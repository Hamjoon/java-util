package com.cedarsoftware.util;

import com.cedarsoftware.util.DeepEquals;
import org.junit.Test;
import static org.junit.Assert.*;

public class DeepEquals_hasCustomEquals_4_SBTest {

    // A simple class that does NOT override equals()
    static class NoEquals {
        int value;
        NoEquals(int v) { this.value = v; }
    }

    // A class that overrides equals()
    static class OverridesEquals {
        int id;
        OverridesEquals(int id) { this.id = id; }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof OverridesEquals)) return false;
            OverridesEquals that = (OverridesEquals) o;
            return this.id == that.id;
        }

        @Override
        public int hashCode() {
            return Integer.hashCode(id);
        }
    }

    // Subclass that inherits the overridden equals() from OverridesEquals
    static class SubOverrides extends OverridesEquals {
        SubOverrides(int id) { super(id); }
    }

    // Subclass of a class that does NOT override equals()
    static class SubNoEquals extends NoEquals {
        SubNoEquals(int v) { super(v); }
    }

    @Test
    public void testHasCustomEquals() {
        // Directly test a class without a custom equals()
        assertFalse("NoEquals should not have a custom equals()", DeepEquals.hasCustomEquals(NoEquals.class));

        // Directly test a class with a custom equals()
        assertTrue("OverridesEquals should have a custom equals()", DeepEquals.hasCustomEquals(OverridesEquals.class));

        // Subclass that inherits the custom equals() should also be reported as having one
        assertTrue("SubOverrides should be reported as having a custom equals() via inheritance",
                DeepEquals.hasCustomEquals(SubOverrides.class));

        // Subclass of a class without custom equals() should still report false
        assertFalse("SubNoEquals should not have a custom equals()", DeepEquals.hasCustomEquals(SubNoEquals.class));

        // Verify caching behavior by calling again and expecting the same results
        assertFalse("Cached result for NoEquals should remain false", DeepEquals.hasCustomEquals(NoEquals.class));
        assertTrue("Cached result for OverridesEquals should remain true", DeepEquals.hasCustomEquals(OverridesEquals.class));
        assertTrue("Cached result for SubOverrides should remain true", DeepEquals.hasCustomEquals(SubOverrides.class));
        assertFalse("Cached result for SubNoEquals should remain false", DeepEquals.hasCustomEquals(SubNoEquals.class));
    }
}
