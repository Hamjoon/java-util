package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentNavigableSetNullSafe_contains_21_STest {

    @Test
    public void testContains() {
        // Create a null‑safe concurrent navigable set for Strings
        ConcurrentNavigableSetNullSafe<String> set = new ConcurrentNavigableSetNullSafe<>();

        // Populate the set with a regular element and a null element
        assertTrue("Adding a non‑null element should succeed", set.add("alpha"));
        assertTrue("Adding a null element should succeed", set.add(null));

        // Verify that contains correctly reports presence of the non‑null element
        assertTrue("Set should contain the element that was added", set.contains("alpha"));

        // Verify that contains correctly reports presence of the null element
        assertTrue("Set should contain null after it has been added", set.contains(null));

        // Verify that contains returns false for an element that was never added
        assertFalse("Set should not contain an element that was never added", set.contains("beta"));

        // Verify that contains returns false for null after it has been removed
        assertTrue("Removal of null should succeed", set.remove(null));
        assertFalse("Set should no longer contain null after removal", set.contains(null));
    }
}
