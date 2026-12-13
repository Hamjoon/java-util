package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveSet_isEmpty_4_SDUTest {

    @Test
    public void testIsEmpty() {
        // Create an empty CaseInsensitiveSet
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();

        // The set should be empty initially
        assertTrue("Newly created set must be empty", set.isEmpty());

        // Add an element (mixed case) and verify the set is no longer empty
        set.add("HelloWorld");
        assertFalse("Set should not be empty after adding an element", set.isEmpty());

        // Remove the element using a different case and verify the set becomes empty again
        set.remove("helloworld");
        assertTrue("Set should be empty after removing the only element (case‑insensitive)", set.isEmpty());

        // Add two elements that differ only by case; the set should still contain only one logical element
        set.add("Test");
        set.add("test"); // duplicate in case‑insensitive view
        assertFalse("Set should not be empty after adding elements", set.isEmpty());
        assertEquals("CaseInsensitiveSet should treat case‑variant strings as a single element", 1, set.size());

        // Clear the set and verify emptiness
        set.clear();
        assertTrue("Set should be empty after clear()", set.isEmpty());
    }
}
