package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentNavigableSetNullSafe_add_22_STest {

    @Test
    public void testAdd() {
        // Create a null‑safe concurrent navigable set for Strings
        ConcurrentNavigableSetNullSafe<String> set = new ConcurrentNavigableSetNullSafe<>();

        // Adding a non‑null element should succeed and return true
        assertTrue("Adding a non‑null element must return true", set.add("first"));
        assertTrue("Set must contain the added element", set.contains("first"));
        assertEquals("Set size must be 1 after first add", 1, set.size());

        // Adding the same element again should return false (set semantics)
        assertFalse("Adding a duplicate element must return false", set.add("first"));
        assertEquals("Set size must remain 1 after duplicate add", 1, set.size());

        // Adding a null element – the current implementation treats null as a regular element,
        // so it returns true, the set contains null, and the size grows.
        assertTrue("Adding null must return true (current implementation)", set.add(null));
        assertTrue("Set must contain null after adding it", set.contains(null));
        assertEquals("Set size must be 2 after adding null", 2, set.size());

        // Adding another distinct non‑null element should succeed
        assertTrue("Adding a second distinct element must return true", set.add("second"));
        assertTrue("Set must contain the second element", set.contains("second"));
        assertEquals("Set size must be 3 after adding three distinct elements", 3, set.size());
    }
}
