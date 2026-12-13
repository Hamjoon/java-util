package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class CompactSet_isEmpty_3_STest {

    @Test
    public void testIsEmpty() {
        // Create an empty CompactSet and verify isEmpty() returns true
        CompactSet<String> set = new CompactSet<>();
        assertTrue("Newly created set should be empty", set.isEmpty());

        // Add an element and verify isEmpty() returns false
        set.add("element");
        assertFalse("Set with one element should not be empty", set.isEmpty());

        // Remove the element via clear() and verify isEmpty() returns true again
        set.clear();
        assertTrue("Set after clear() should be empty", set.isEmpty());
    }
}
