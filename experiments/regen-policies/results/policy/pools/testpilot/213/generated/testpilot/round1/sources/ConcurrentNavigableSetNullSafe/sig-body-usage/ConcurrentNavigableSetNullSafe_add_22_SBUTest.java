package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentNavigableSetNullSafe_add_22_SBUTest {

    @Test
    public void testAdd() {
        // Create an empty ConcurrentNavigableSetNullSafe instance
        ConcurrentNavigableSetNullSafe<String> set = new ConcurrentNavigableSetNullSafe<>();

        // Adding a non‑null element for the first time should succeed
        assertTrue("First addition of \"alpha\" should return true", set.add("alpha"));
        // Adding the same element again should be a no‑op and return false
        assertFalse("Second addition of \"alpha\" should return false", set.add("alpha"));

        // Adding null for the first time should succeed (null‑safe handling)
        assertTrue("First addition of null should return true", set.add(null));
        // Adding null again should be a no‑op and return false
        assertFalse("Second addition of null should return false", set.add(null));

        // Verify that the set contains the expected elements
        assertTrue("Set should contain \"alpha\"", set.contains("alpha"));
        assertTrue("Set should contain null", set.contains(null));

        // Verify the size reflects the two distinct entries
        assertEquals("Set size should be 2 (\"alpha\" and null)", 2, set.size());
    }
}
