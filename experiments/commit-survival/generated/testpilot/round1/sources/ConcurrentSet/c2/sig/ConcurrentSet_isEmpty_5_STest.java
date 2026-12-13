package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentSet_isEmpty_5_STest {

    @Test
    public void testIsEmpty() {
        // Create a fresh ConcurrentSet instance
        ConcurrentSet<String> set = new ConcurrentSet<>();

        // A newly created set must be empty
        assertTrue("Newly created set should be empty", set.isEmpty());

        // After adding an element, the set must report non‑empty
        set.add("element");
        assertFalse("Set should not be empty after adding an element", set.isEmpty());

        // Removing the only element should bring the set back to empty
        set.remove("element");
        assertTrue("Set should be empty after removing the element", set.isEmpty());
    }
}
