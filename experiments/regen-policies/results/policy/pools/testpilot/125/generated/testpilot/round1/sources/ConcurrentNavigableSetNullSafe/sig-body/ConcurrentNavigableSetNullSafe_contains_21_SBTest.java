package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.concurrent.ConcurrentSkipListSet;

/**
 * Tests for {@link ConcurrentNavigableSetNullSafe#contains(Object)}.
 */
public class ConcurrentNavigableSetNullSafe_contains_21_SBTest {

    @Test
    public void testContains() {
        // Create a null‑safe navigable set backed by a ConcurrentSkipListSet
        ConcurrentNavigableSetNullSafe<String> set =
                new ConcurrentNavigableSetNullSafe<>(new ConcurrentSkipListSet<>());

        // Empty set – should not contain anything, including null
        assertFalse("Empty set should not contain null", set.contains(null));
        assertFalse("Empty set should not contain \"foo\"", set.contains("foo"));

        // Add a non‑null element and verify containment
        assertTrue("Adding a non‑null element should succeed", set.add("foo"));
        assertTrue("Set should contain \"foo\" after addition", set.contains("foo"));
        assertFalse("Set should not contain \"bar\" (not added)", set.contains("bar"));

        // Add a null element and verify containment
        assertTrue("Adding null should succeed", set.add(null));
        assertTrue("Set should contain null after addition", set.contains(null));

        // Verify that contains returns false for an object of a different type
        assertFalse("Set should not contain an Integer when it holds Strings", set.contains(123));

        // Remove null and verify it is no longer contained
        assertTrue("Removing null should succeed", set.remove(null));
        assertFalse("Set should not contain null after removal", set.contains(null));

        // Remove the non‑null element and verify
        assertTrue("Removing \"foo\" should succeed", set.remove("foo"));
        assertFalse("Set should not contain \"foo\" after removal", set.contains("foo"));
    }
}
