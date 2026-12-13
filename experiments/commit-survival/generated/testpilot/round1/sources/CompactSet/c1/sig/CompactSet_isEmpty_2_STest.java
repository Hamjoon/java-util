package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class CompactSet_isEmpty_2_STest {

    @Test
    public void testIsEmpty() {
        // Create a new CompactSet; it should be empty.
        CompactSet<String> set = new CompactSet<>();
        assertTrue("A newly created CompactSet must be empty", set.isEmpty());

        // Add an element; the set should no longer be empty.
        set.add("element");
        assertFalse("CompactSet should report non‑empty after adding an element", set.isEmpty());

        // Clear the set; it should be empty again.
        set.clear();
        assertTrue("CompactSet should be empty after clear()", set.isEmpty());
    }
}
