package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveSet_isEmpty_4_SBTest {

    @Test
    public void testIsEmpty() {
        // Create an empty CaseInsensitiveSet
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();

        // Initially the set should be empty
        assertTrue("Set should be empty initially", set.isEmpty());

        // Add an element (case-insensitive handling is not relevant for emptiness)
        set.add("Hello");
        assertFalse("Set should not be empty after adding an element", set.isEmpty());

        // Add another element with different case to ensure it is treated as distinct for size
        set.add("world");
        assertFalse("Set should still not be empty after adding a second element", set.isEmpty());

        // Remove one element
        set.remove("Hello");
        assertFalse("Set should still not be empty after removing one of two elements", set.isEmpty());

        // Remove the remaining element
        set.remove("world");
        assertTrue("Set should be empty after removing all elements", set.isEmpty());

        // Re‑add using a different case to verify that the set treats it as the same key for emptiness
        set.add("TeSt");
        assertFalse("Set should not be empty after adding a new element", set.isEmpty());
        set.remove("test"); // different case, should remove the same entry
        assertTrue("Set should be empty after removing the element with different case", set.isEmpty());
    }
}
