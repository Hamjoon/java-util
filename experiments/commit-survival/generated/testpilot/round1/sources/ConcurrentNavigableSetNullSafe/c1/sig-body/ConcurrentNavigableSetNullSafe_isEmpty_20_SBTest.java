package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentNavigableSetNullSafe_isEmpty_20_SBTest {

    @Test
    public void testIsEmpty() {
        // Create an instance of the class under test.
        // The no‑arg constructor creates an internal empty ConcurrentSkipListSet.
        ConcurrentNavigableSetNullSafe<String> set = new ConcurrentNavigableSetNullSafe<>();

        // The set should be empty immediately after construction.
        assertTrue("A newly created set must be empty", set.isEmpty());

        // Add an element and verify that the set is no longer empty.
        set.add("first");
        assertFalse("After adding an element the set must not be empty", set.isEmpty());

        // Remove the element and verify that the set becomes empty again.
        set.remove("first");
        assertTrue("After removing the only element the set must be empty again", set.isEmpty());
    }
}
