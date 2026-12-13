package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveSet_isEmpty_4_STest {

    @Test
    public void testIsEmpty() {
        // Create an empty CaseInsensitiveSet
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();

        // The set should report as empty initially
        assertTrue("Newly created set must be empty", set.isEmpty());

        // Add an element and verify the set is no longer empty
        set.add("FirstElement");
        assertFalse("Set should not be empty after adding an element", set.isEmpty());

        // Add another element with different case to ensure case‑insensitivity does not affect emptiness
        set.add("secondelement");
        assertFalse("Set should still not be empty after adding a second element", set.isEmpty());

        // Clear the set and verify it becomes empty again
        set.clear();
        assertTrue("Set should be empty after clear()", set.isEmpty());

        // Add a null element (if supported) and verify emptiness semantics
        // Some implementations may reject null; guard against possible UnsupportedOperationException
        try {
            set.add(null);
            assertFalse("Set should not be empty after adding null (if allowed)", set.isEmpty());
            set.clear();
            assertTrue("Set should be empty after clearing null element", set.isEmpty());
        } catch (Exception ignored) {
            // If null is not supported, the test still passes because emptiness behavior is already verified
        }
    }
}
