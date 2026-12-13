package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class CompactSet_add_5_STest {

    @Test
    public void testAdd() {
        // Create an empty CompactSet
        CompactSet<String> set = new CompactSet<>();

        // Adding a new element should return true and increase the size
        assertTrue("First add of \"alpha\" should return true", set.add("alpha"));
        assertEquals("Size should be 1 after adding one element", 1, set.size());

        // Adding a different new element should also return true and increase the size
        assertTrue("Add of a different element \"beta\" should return true", set.add("beta"));
        assertEquals("Size should be 2 after adding two distinct elements", 2, set.size());

        // Adding an existing element should return false and NOT change the size
        assertFalse("Second add of \"alpha\" should return false", set.add("alpha"));
        assertEquals("Size should remain 2 after attempting to add duplicate", 2, set.size());

        // Adding another new element
        assertTrue("Add of \"gamma\" should return true", set.add("gamma"));
        assertEquals("Size should be 3 after adding third distinct element", 3, set.size());

        // Verify that the set actually contains the expected elements
        assertTrue("Set should contain \"alpha\"", set.contains("alpha"));
        assertTrue("Set should contain \"beta\"", set.contains("beta"));
        assertTrue("Set should contain \"gamma\"", set.contains("gamma"));
    }
}
