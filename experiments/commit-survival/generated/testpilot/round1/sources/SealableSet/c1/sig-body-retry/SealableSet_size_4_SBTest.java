package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class SealableSet_size_4_SBTest {

    @Test
    public void testSize() {
        // Create an empty SealableSet and verify its initial size
        SealableSet<String> set = new SealableSet<String>();
        assertEquals("Initial size should be 0", 0, set.size());

        // Add two distinct elements and verify the size updates correctly
        set.add("alpha");
        set.add("beta");
        assertEquals("Size should be 2 after adding two distinct elements", 2, set.size());

        // Adding a duplicate element must not change the size (Set semantics)
        set.add("alpha");
        assertEquals("Size should remain 2 after attempting to add a duplicate", 2, set.size());

        // Add a third distinct element and verify the size again
        set.add("gamma");
        assertEquals("Size should be 3 after adding a third distinct element", 3, set.size());
    }
}
