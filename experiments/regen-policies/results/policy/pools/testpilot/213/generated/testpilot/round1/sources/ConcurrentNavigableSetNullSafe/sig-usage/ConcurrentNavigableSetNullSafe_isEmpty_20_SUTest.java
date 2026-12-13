package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentNavigableSetNullSafe_isEmpty_20_SUTest {

    @Test
    public void testIsEmpty() {
        // Create an empty ConcurrentNavigableSetNullSafe instance
        ConcurrentNavigableSetNullSafe<Integer> set = new ConcurrentNavigableSetNullSafe<>();

        // The set should report empty initially
        assertTrue("Newly created set must be empty", set.isEmpty());

        // Add an element and verify that the set is no longer empty
        set.add(42);
        assertFalse("Set should not be empty after adding an element", set.isEmpty());

        // Remove the element (via clear) and verify that it becomes empty again
        set.clear();
        assertTrue("Set should be empty after clear()", set.isEmpty());
    }
}
