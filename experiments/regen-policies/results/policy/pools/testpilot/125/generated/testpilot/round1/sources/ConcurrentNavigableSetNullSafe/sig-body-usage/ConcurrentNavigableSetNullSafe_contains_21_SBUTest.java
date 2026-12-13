package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentNavigableSetNullSafe_contains_21_SBUTest {

    @Test
    public void testContains() {
        // Create an empty ConcurrentNavigableSetNullSafe instance
        ConcurrentNavigableSetNullSafe<String> set = new ConcurrentNavigableSetNullSafe<>();

        // Initially the set should not contain any element, including null
        assertFalse("Empty set should not contain \"any\"", set.contains("any"));
        assertFalse("Empty set should not contain null", set.contains(null));

        // Add a mix of non‑null and null elements
        set.add("first");
        set.add(null);
        set.add("second");

        // Verify that the added elements are reported as present
        assertTrue("Set should contain \"first\"", set.contains("first"));
        assertTrue("Set should contain \"second\"", set.contains("second"));
        assertTrue("Set should contain null", set.contains(null));

        // Verify that an element that was never added is reported as absent
        assertFalse("Set should not contain \"third\"", set.contains("third"));

        // Remove the null element and verify that it is no longer reported as present
        set.remove(null);
        assertFalse("Set should no longer contain null after removal", set.contains(null));
    }
}
