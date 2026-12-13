package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class CompactSet_contains_3_SBUTest {

    @Test
    public void testContains() {
        // Create an empty CompactSet
        CompactSet<String> set = new CompactSet<>();

        // Empty set should not contain anything (including null)
        assertFalse("Empty set should not contain \"foo\"", set.contains("foo"));
        assertFalse("Empty set should not contain null", set.contains(null));

        // Add elements, including null
        assertTrue("Add should succeed for \"first\"", set.add("first"));
        assertTrue("Add should succeed for null", set.add(null));
        assertTrue("Add should succeed for \"second\"", set.add("second"));

        // Verify that the added elements are reported as contained
        assertTrue("Set should contain \"first\"", set.contains("first"));
        assertTrue("Set should contain null", set.contains(null));
        assertTrue("Set should contain \"second\"", set.contains("second"));

        // Verify that a non‑present element is not reported as contained
        assertFalse("Set should not contain \"third\"", set.contains("third"));

        // Remove an element and verify that it is no longer contained
        assertTrue("Remove should succeed for \"first\"", set.remove("first"));
        assertFalse("Set should no longer contain \"first\" after removal", set.contains("first"));

        // Verify that removal of null works as expected
        assertTrue("Remove should succeed for null", set.remove(null));
        assertFalse("Set should no longer contain null after removal", set.contains(null));

        // Ensure that contains works safely with an object of a different type
        assertFalse("Set should not contain an Integer even if value matches a String hash", set.contains(123));
    }
}
