package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentNavigableSetNullSafe_contains_21_STest {

    @Test
    public void testContains() {
        // Create a null‑safe concurrent navigable set for Strings
        ConcurrentNavigableSetNullSafe<String> set = new ConcurrentNavigableSetNullSafe<>();

        // Populate the set with a few non‑null elements
        set.add("alpha");
        set.add("beta");
        set.add("gamma");

        // Positive case: the set should contain an element that was added
        assertTrue("Set should contain 'beta'", set.contains("beta"));

        // Negative case: the set should not contain an element that was never added
        assertFalse("Set should not contain 'delta'", set.contains("delta"));

        // Null‑safety case: calling contains(null) must not throw and must return false
        try {
            boolean result = set.contains(null);
            assertFalse("Set should return false for null argument", result);
        } catch (Exception e) {
            fail("contains(null) should not throw an exception, but threw: " + e);
        }
    }
}
