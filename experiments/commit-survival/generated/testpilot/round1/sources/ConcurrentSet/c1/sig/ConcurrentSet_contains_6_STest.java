package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentSet_contains_6_STest {

    @Test
    public void testContains() {
        // Create an empty ConcurrentSet
        ConcurrentSet<String> set = new ConcurrentSet<>();

        // Initially the set should not contain any element
        assertFalse("Set should not contain \"alpha\" before it is added", set.contains("alpha"));
        assertFalse("Set should not contain null before any element is added", set.contains(null));

        // Add an element and verify that contains returns true
        set.add("alpha");
        assertTrue("Set should contain \"alpha\" after it is added", set.contains("alpha"));

        // Verify that a different element is still not present
        assertFalse("Set should not contain \"beta\" which has not been added", set.contains("beta"));

        // Add a second element and verify both are present
        set.add("beta");
        assertTrue("Set should contain \"beta\" after it is added", set.contains("beta"));
        assertTrue("Set should still contain \"alpha\" after adding another element", set.contains("alpha"));

        // Remove an element and verify that it is no longer reported as present
        set.remove("alpha");
        assertFalse("Set should not contain \"alpha\" after it is removed", set.contains("alpha"));
        assertTrue("Set should still contain \"beta\" after removing a different element", set.contains("beta"));

        // Ensure that contains(null) safely returns false (ConcurrentSet does not allow null entries)
        assertFalse("Set should return false for contains(null) when null is not present", set.contains(null));
    }
}
