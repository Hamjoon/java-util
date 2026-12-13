package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentNavigableSetNullSafe_remove_23_SBUTest {

    @Test
    public void testRemove() {
        // Create a new set instance
        ConcurrentNavigableSetNullSafe<String> set = new ConcurrentNavigableSetNullSafe<>();

        // Populate the set with a couple of non‑null elements
        assertTrue("Element \"a\" should be added", set.add("a"));
        assertTrue("Element \"b\" should be added", set.add("b"));

        // Verify removal of an existing element returns true and the element disappears
        assertTrue("Removing existing element \"a\" should return true", set.remove("a"));
        assertFalse("Set should no longer contain \"a\" after removal", set.contains("a"));

        // Verify removal of a non‑existent element returns false
        assertFalse("Removing non‑existent element \"c\" should return false", set.remove("c"));

        // Test null handling – the class is designed to be null‑safe
        assertTrue("Adding null should succeed", set.add(null));
        assertTrue("Set should contain null after addition", set.contains(null));
        assertTrue("Removing null should return true", set.remove(null));
        assertFalse("Set should no longer contain null after removal", set.contains(null));
    }
}
