package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class CompactSet_isEmpty_2_SBTest {

    @Test
    public void testIsEmpty() {
        // Create a new CompactSet – it should be empty.
        CompactSet<String> set = new CompactSet<>();
        assertTrue("A newly created CompactSet must be empty", set.isEmpty());

        // Add an element – the set must no longer be empty.
        set.add("element");
        assertFalse("CompactSet should report non‑empty after adding an element", set.isEmpty());

        // Remove the element – the set should be empty again.
        set.remove("element");
        assertTrue("CompactSet should be empty after removing the only element", set.isEmpty());
    }
}
