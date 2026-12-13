package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentSet_contains_6_SBTest {

    @Test
    public void testContains() {
        // Create an empty ConcurrentSet of Strings
        ConcurrentSet<String> set = new ConcurrentSet<>();

        // The set should not contain any element initially
        assertFalse("Empty set should not contain \"alpha\"", set.contains("alpha"));
        assertFalse("Empty set should not contain null", set.contains(null));

        // Add a non‑null element and verify containment
        set.add("alpha");
        assertTrue("Set should contain \"alpha\" after it is added", set.contains("alpha"));
        assertFalse("Set should not contain \"beta\" which was never added", set.contains("beta"));

        // Add a second distinct element
        set.add("beta");
        assertTrue("Set should contain \"beta\" after it is added", set.contains("beta"));
        assertTrue("Set should still contain \"alpha\"", set.contains("alpha"));

        // Add a null element (ConcurrentSet supports null via internal wrapping)
        set.add(null);
        assertTrue("Set should contain null after it is added", set.contains(null));

        // Remove an element and verify it is no longer reported as contained
        set.remove("alpha");
        assertFalse("Set should not contain \"alpha\" after removal", set.contains("alpha"));
        assertTrue("Set should still contain \"beta\"", set.contains("beta"));
        assertTrue("Set should still contain null", set.contains(null));
    }
}
