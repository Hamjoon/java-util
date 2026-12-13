package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.concurrent.ConcurrentSkipListSet;

/**
 * Tests for {@link ConcurrentNavigableSetNullSafe#contains(Object)}.
 */
public class ConcurrentNavigableSetNullSafe_contains_21_SBUTest {

    @Test
    public void testContains() {
        // Create a null‑safe concurrent navigable set backed by a ConcurrentSkipListSet
        ConcurrentNavigableSetNullSafe<String> set =
                new ConcurrentNavigableSetNullSafe<>(new ConcurrentSkipListSet<>());

        // Initially the set is empty – contains should be false for any element
        assertFalse("Empty set should not contain any element", set.contains("any"));
        assertFalse("Empty set should not contain null", set.contains(null));

        // Add normal elements and a null element
        assertTrue("Add should succeed for non‑null element", set.add("first"));
        assertTrue("Add should succeed for null element", set.add(null));
        assertTrue("Add should succeed for another non‑null element", set.add("second"));

        // Verify that contains correctly reports presence of each element
        assertTrue("Set should contain the previously added null", set.contains(null));
        assertTrue("Set should contain 'first'", set.contains("first"));
        assertTrue("Set should contain 'second'", set.contains("second"));

        // Verify that a non‑present element is reported as absent
        assertFalse("Set should not contain an element that was never added", set.contains("missing"));

        // Verify that a value of a different type does not cause a ClassCastException and returns false
        assertFalse("Set should return false for an object of an incompatible type", set.contains(123));
    }
}
