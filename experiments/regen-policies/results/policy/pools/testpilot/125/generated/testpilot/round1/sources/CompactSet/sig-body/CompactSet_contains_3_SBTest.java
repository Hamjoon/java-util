package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class CompactSet_contains_3_SBTest {

    @Test
    public void testContains() {
        // Create a CompactSet and populate it with a few elements
        CompactSet<String> set = new CompactSet<>();
        assertTrue("Set should be empty initially", set.isEmpty());

        // Add normal (non‑null) elements
        set.add("alpha");
        set.add("beta");
        set.add("gamma");

        // Verify that the added elements are reported as contained
        assertTrue("Set should contain 'alpha'", set.contains("alpha"));
        assertTrue("Set should contain 'beta'", set.contains("beta"));
        assertTrue("Set should contain 'gamma'", set.contains("gamma"));

        // Verify that an element not added is not contained
        assertFalse("Set should not contain 'delta'", set.contains("delta"));

        // Add a null element and verify that contains correctly handles null
        set.add(null);
        assertTrue("Set should contain null after it is added", set.contains(null));

        // Verify that contains returns false for a completely unrelated type
        assertFalse("Set should not contain an Integer value", set.contains(42));

        // Ensure that removal of an element updates the contains result
        set.remove("beta");
        assertFalse("Set should no longer contain 'beta' after removal", set.contains("beta"));
    }
}
