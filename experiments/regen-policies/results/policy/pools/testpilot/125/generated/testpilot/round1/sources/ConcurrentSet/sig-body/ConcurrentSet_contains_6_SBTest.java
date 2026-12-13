package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentSet_contains_6_SBTest {

    @Test
    public void testContains() {
        // Create an empty ConcurrentSet of Strings
        ConcurrentSet<String> set = new ConcurrentSet<>();

        // The set should not contain any element that has not been added
        assertFalse("Empty set should not contain \"alpha\"", set.contains("alpha"));
        assertFalse("Empty set should not contain null", set.contains(null));

        // Add a few elements
        set.add("alpha");
        set.add("beta");

        // Verify that the added elements are reported as present
        assertTrue("Set should contain \"alpha\" after it was added", set.contains("alpha"));
        assertTrue("Set should contain \"beta\" after it was added", set.contains("beta"));

        // Verify that an element that was never added is reported as absent
        assertFalse("Set should not contain \"gamma\" (never added)", set.contains("gamma"));

        // Verify that contains works correctly after removing an element
        set.remove("alpha");
        assertFalse("Set should not contain \"alpha\" after removal", set.contains("alpha"));
        assertTrue("Set should still contain \"beta\" after removing another element", set.contains("beta"));
    }
}
