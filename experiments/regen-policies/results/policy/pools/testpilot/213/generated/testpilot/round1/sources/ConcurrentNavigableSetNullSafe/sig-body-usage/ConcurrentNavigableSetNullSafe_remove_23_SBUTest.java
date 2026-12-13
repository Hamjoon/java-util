package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentNavigableSetNullSafe_remove_23_SBUTest {

    @Test
    public void testRemove() {
        // Create a new ConcurrentNavigableSetNullSafe instance
        ConcurrentNavigableSetNullSafe<String> set = new ConcurrentNavigableSetNullSafe<>();

        // Populate the set with a few values, including a null element
        assertTrue("add('a') should succeed", set.add("a"));
        assertTrue("add('b') should succeed", set.add("b"));
        assertTrue("add(null) should succeed", set.add(null));

        // Verify initial containment
        assertTrue("set should contain 'a'", set.contains("a"));
        assertTrue("set should contain 'b'", set.contains("b"));
        assertTrue("set should contain null", set.contains(null));

        // Remove an existing non‑null element
        assertTrue("remove('a') should return true", set.remove("a"));
        assertFalse("set should no longer contain 'a'", set.contains("a"));

        // Attempt to remove a non‑existent element
        assertFalse("remove('c') should return false", set.remove("c"));

        // Remove the null element (maskNull handling)
        assertTrue("remove(null) should return true", set.remove(null));
        assertFalse("set should no longer contain null", set.contains(null));

        // Ensure other elements are still present
        assertTrue("set should still contain 'b'", set.contains("b"));
    }
}
