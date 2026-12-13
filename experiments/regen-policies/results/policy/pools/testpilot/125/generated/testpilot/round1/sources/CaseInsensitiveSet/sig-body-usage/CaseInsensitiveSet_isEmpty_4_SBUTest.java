package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Arrays;

public class CaseInsensitiveSet_isEmpty_4_SBUTest {

    @Test
    public void testIsEmpty() {
        // Create a new, empty set
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        assertTrue("A newly created set must be empty", set.isEmpty());

        // Add a single element and verify the set is no longer empty
        set.add("Test");
        assertFalse("Set should not be empty after adding an element", set.isEmpty());

        // Remove the element using a different case to confirm case‑insensitivity
        set.remove("test");
        assertTrue("Set should be empty after removing the only element", set.isEmpty());

        // Add several elements, verify non‑empty, then clear and verify empty again
        set.addAll(Arrays.asList("Alpha", "Beta", "Gamma"));
        assertFalse("Set should not be empty after adding multiple elements", set.isEmpty());

        set.clear();
        assertTrue("Set should be empty after clear()", set.isEmpty());
    }
}
