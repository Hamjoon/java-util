package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class CompactSet_isEmpty_2_STest {

    @Test
    public void testIsEmpty() {
        // A newly created CompactSet must be empty.
        CompactSet<String> set = new CompactSet<>();
        assertTrue("A new CompactSet should be empty", set.isEmpty());

        // After adding an element it must report non‑empty.
        set.add("element");
        assertFalse("CompactSet should not be empty after adding an element", set.isEmpty());

        // Removing the element should bring it back to the empty state.
        set.remove("element");
        assertTrue("CompactSet should be empty after removing the only element", set.isEmpty());
    }
}
