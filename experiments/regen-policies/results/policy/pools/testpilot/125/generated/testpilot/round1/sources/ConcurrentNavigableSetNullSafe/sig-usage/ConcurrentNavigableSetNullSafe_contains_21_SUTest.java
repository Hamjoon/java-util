package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentNavigableSetNullSafe_contains_21_SUTest {

    @Test
    public void testContains() {
        // Create an empty set and verify that contains returns false for any value
        ConcurrentNavigableSetNullSafe<String> set = new ConcurrentNavigableSetNullSafe<>();
        assertFalse("Empty set should not contain any element", set.contains("any"));
        assertFalse("Empty set should not contain null", set.contains(null));

        // Populate the set with a null and two non‑null values
        set.add("first");
        set.add(null);
        set.add("second");

        // Verify that contains correctly identifies present elements
        assertTrue("Set should contain the string \"first\"", set.contains("first"));
        assertTrue("Set should contain the string \"second\"", set.contains("second"));
        assertTrue("Set should contain null", set.contains(null));

        // Verify that contains returns false for an element that was never added
        assertFalse("Set should not contain a missing element", set.contains("missing"));

        // Verify that contains does not throw when queried with an incompatible type
        // (e.g., Integer) and simply returns false
        assertFalse("Set should return false for an element of a different type", set.contains(123));
    }
}
