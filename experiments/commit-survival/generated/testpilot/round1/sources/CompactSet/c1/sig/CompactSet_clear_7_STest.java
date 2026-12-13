package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactSet;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class CompactSet_clear_7_STest {

    @Test
    public void testClear() {
        // Create a new CompactSet and verify it starts empty
        CompactSet<String> set = new CompactSet<>();
        assertTrue("Set should be empty initially", set.isEmpty());
        assertEquals("Initial size should be 0", 0, set.size());

        // Populate the set with a few distinct elements
        set.add("alpha");
        set.add("beta");
        set.add("gamma");
        assertFalse("Set should not be empty after adds", set.isEmpty());
        assertEquals("Size should reflect number of added elements", 3, set.size());
        assertTrue(set.contains("alpha"));
        assertTrue(set.contains("beta"));
        assertTrue(set.contains("gamma"));

        // Invoke clear and verify the set is emptied
        set.clear();
        assertTrue("Set should be empty after clear()", set.isEmpty());
        assertEquals("Size should be 0 after clear()", 0, set.size());
        assertFalse("Previously added element should no longer be present", set.contains("alpha"));
        assertFalse("Iterator should have no elements after clear()", set.iterator().hasNext());

        // Ensure the set can be reused after clear
        set.add("delta");
        assertEquals("Size should be 1 after adding post‑clear", 1, set.size());
        assertTrue("Newly added element should be present", set.contains("delta"));
    }
}
