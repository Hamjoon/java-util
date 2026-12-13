package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveSet_isEmpty_4_SBTest {

    @Test
    public void testIsEmpty() {
        // Create an empty CaseInsensitiveSet
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();

        // Verify that a newly created set reports as empty
        assertTrue("Newly created set should be empty", set.isEmpty());

        // Add a single element and verify the set is no longer empty
        set.add("Hello");
        assertFalse("Set should not be empty after adding an element", set.isEmpty());

        // Add the same element with different case; the set remains non‑empty
        set.add("hello");
        assertFalse("Set should still not be empty after adding a duplicate (case‑insensitive)", set.isEmpty());

        // Clear the set and verify it reports as empty again
        set.clear();
        assertTrue("Set should be empty after clear()", set.isEmpty());
    }
}
