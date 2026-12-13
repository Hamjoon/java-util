package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Arrays;

public class ConcurrentSet_clear_16_SBUTest {

    @Test
    public void testClear() {
        // Create a new ConcurrentSet and verify it starts empty
        ConcurrentSet<Integer> set = new ConcurrentSet<>();
        assertTrue("Set should be empty initially", set.isEmpty());
        assertEquals("Initial size should be 0", 0, set.size());

        // Populate the set with a few elements
        set.add(1);
        set.add(2);
        set.add(3);
        assertFalse("Set should not be empty after adds", set.isEmpty());
        assertEquals("Size should reflect number of added elements", 3, set.size());
        assertTrue("Set should contain all added elements",
                set.containsAll(Arrays.asList(1, 2, 3)));

        // Invoke clear and verify the set is empty again
        set.clear();
        assertTrue("Set should be empty after clear", set.isEmpty());
        assertEquals("Size should be 0 after clear", 0, set.size());
        assertFalse("Previously added element should no longer be present", set.contains(1));

        // Ensure the set can be reused after clear
        set.add(4);
        assertEquals("Size should be 1 after adding a new element post‑clear", 1, set.size());
        assertTrue("Set should contain the newly added element", set.contains(4));
    }
}
