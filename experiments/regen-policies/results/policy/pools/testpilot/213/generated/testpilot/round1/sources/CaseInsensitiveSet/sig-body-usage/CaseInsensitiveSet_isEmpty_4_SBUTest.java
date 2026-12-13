package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Arrays;

public class CaseInsensitiveSet_isEmpty_4_SBUTest {

    @Test
    public void testIsEmpty() {
        // Create a fresh set – it must be empty.
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        assertTrue("A newly created set should be empty", set.isEmpty());

        // Add a single element and verify the set is no longer empty.
        set.add("Hello");
        assertFalse("Set should not be empty after adding an element", set.isEmpty());

        // Remove the element using a different case (the set is case‑insensitive)
        // and verify it becomes empty again.
        set.remove("hello");
        assertTrue("Set should be empty after removing the element", set.isEmpty());

        // Add several elements at once and confirm the set reports non‑empty.
        set.addAll(Arrays.asList("One", "Two", "Three"));
        assertFalse("Set should not be empty after adding multiple elements", set.isEmpty());

        // Clear the set and ensure it reports empty.
        set.clear();
        assertTrue("Set should be empty after clear()", set.isEmpty());
    }
}
