package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class CompactSet_contains_3_SUTest {

    @Test
    public void testContains() {
        // Create an empty CompactSet
        CompactSet<String> set = new CompactSet<>();

        // Empty set should not contain any element, including null
        assertFalse("Empty set should not contain \"a\"", set.contains("a"));
        assertFalse("Empty set should not contain null", set.contains(null));

        // Add a non‑null element and verify containment
        set.add("first");
        assertTrue("Set should contain \"first\" after addition", set.contains("first"));
        assertFalse("Set should not contain \"second\" yet", set.contains("second"));

        // Add null and verify that null is now reported as present
        set.add(null);
        assertTrue("Set should contain null after addition", set.contains(null));

        // Add another element and verify all present elements are reported correctly
        set.add("second");
        assertTrue("Set should contain \"second\" after addition", set.contains("second"));
        assertTrue("Set should still contain \"first\"", set.contains("first"));
        assertTrue("Set should still contain null", set.contains(null));

        // Verify that a non‑existent element is still reported as absent
        assertFalse("Set should not contain \"third\"", set.contains("third"));
    }
}
