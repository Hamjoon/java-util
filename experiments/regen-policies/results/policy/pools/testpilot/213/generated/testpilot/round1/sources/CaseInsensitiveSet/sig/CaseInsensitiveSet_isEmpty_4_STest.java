package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Collections;

public class CaseInsensitiveSet_isEmpty_4_STest {

    @Test
    public void testIsEmpty() {
        // Create an empty CaseInsensitiveSet
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();

        // The set should be empty initially
        assertTrue("Newly created set must be empty", set.isEmpty());

        // Add an element (case‑insensitive handling is not relevant for isEmpty)
        set.add("Hello");

        // After adding an element the set must no longer be empty
        assertFalse("Set should not be empty after adding an element", set.isEmpty());

        // Remove the element
        set.remove("hello"); // using different case to also verify removal works case‑insensitively

        // The set should be empty again
        assertTrue("Set should be empty after removing the only element", set.isEmpty());

        // Adding a collection of elements should also affect emptiness
        set.addAll(Collections.singleton("World"));
        assertFalse("Set should not be empty after addAll", set.isEmpty());

        // Clear the set
        set.clear();
        assertTrue("Set should be empty after clear()", set.isEmpty());
    }
}
