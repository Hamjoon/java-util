package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentSet_isEmpty_5_SBTest {

    @Test
    public void testIsEmpty() {
        // Create an empty ConcurrentSet
        ConcurrentSet<String> set = new ConcurrentSet<>();

        // The set should be empty right after construction
        assertTrue("Newly created set must be empty", set.isEmpty());

        // Add an element and verify the set is no longer empty
        set.add("element");
        assertFalse("Set should not be empty after adding an element", set.isEmpty());

        // Remove the element and verify the set becomes empty again
        set.remove("element");
        assertTrue("Set should be empty after removing the only element", set.isEmpty());

        // Adding a null element (if allowed) should also affect emptiness
        // ConcurrentSet permits null values; test that behavior as well
        set.add(null);
        assertFalse("Set should not be empty after adding null", set.isEmpty());
        set.remove(null);
        assertTrue("Set should be empty after removing null", set.isEmpty());
    }
}
