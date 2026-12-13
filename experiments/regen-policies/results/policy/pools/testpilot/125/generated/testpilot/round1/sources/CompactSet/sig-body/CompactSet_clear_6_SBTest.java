package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class CompactSet_clear_6_SBTest {

    @Test
    public void testClear() {
        // Create a CompactSet and verify it starts empty
        CompactSet<String> set = new CompactSet<>();
        assertTrue("Set should be empty initially", set.isEmpty());
        assertEquals("Initial size should be 0", 0, set.size());

        // Populate the set
        assertTrue(set.add("alpha"));
        assertTrue(set.add("beta"));
        assertTrue(set.add("gamma"));
        assertEquals("Size after adds should be 3", 3, set.size());
        assertTrue("Set should contain 'alpha'", set.contains("alpha"));
        assertTrue("Set should contain 'beta'", set.contains("beta"));
        assertTrue("Set should contain 'gamma'", set.contains("gamma"));

        // Clear the set
        set.clear();

        // Verify the set is empty after clear
        assertTrue("Set should be empty after clear", set.isEmpty());
        assertEquals("Size should be 0 after clear", 0, set.size());
        assertFalse("Set should not contain 'alpha' after clear", set.contains("alpha"));
        assertFalse("Set should not contain 'beta' after clear", set.contains("beta"));
        assertFalse("Set should not contain 'gamma' after clear", set.contains("gamma"));
        assertFalse("Iterator should have no elements after clear", set.iterator().hasNext());

        // Calling clear again on an already empty set should not cause errors
        set.clear();
        assertTrue("Set should remain empty after second clear", set.isEmpty());
        assertEquals("Size should remain 0 after second clear", 0, set.size());
    }
}
