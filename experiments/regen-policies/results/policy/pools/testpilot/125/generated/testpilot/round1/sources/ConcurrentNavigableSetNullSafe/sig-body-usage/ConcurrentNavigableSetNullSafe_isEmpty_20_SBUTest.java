package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentNavigableSetNullSafe_isEmpty_20_SBUTest {

    @Test
    public void testIsEmpty() {
        // Create a new, empty set
        ConcurrentNavigableSetNullSafe<String> set = new ConcurrentNavigableSetNullSafe<>();

        // Initially it must be empty
        assertTrue("Newly created set should be empty", set.isEmpty());

        // Add an element and verify it is no longer empty
        set.add("first");
        assertFalse("Set should not be empty after adding an element", set.isEmpty());

        // Remove the element and verify emptiness again
        set.remove("first");
        assertTrue("Set should be empty after removing the only element", set.isEmpty());

        // Add multiple elements, clear the set and verify emptiness
        set.addAll(java.util.Arrays.asList("a", "b", "c"));
        assertFalse("Set should not be empty after bulk add", set.isEmpty());

        set.clear();
        assertTrue("Set should be empty after clear()", set.isEmpty());
    }
}
