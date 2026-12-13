package com.cedarsoftware.util;

import com.cedarsoftware.util.CollectionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Set;

public class CollectionUtilities_setOf_5_SDTest {

    @Test
    public void testSetOf() {
        // Test a normal array with duplicates and a null element
        String[] items = {"apple", "banana", "apple", null};
        Set<String> set = CollectionUtilities.setOf(items);

        assertNotNull("Returned set should not be null", set);
        // Duplicates should be removed, null should be kept
        assertEquals("Set should contain three distinct elements (including null)", 3, set.size());
        assertTrue("Set should contain 'apple'", set.contains("apple"));
        assertTrue("Set should contain 'banana'", set.contains("banana"));
        assertTrue("Set should contain null", set.contains(null));

        // Test the var‑args overload with no arguments – should return an empty set
        Set<Integer> emptySet = CollectionUtilities.setOf();
        assertNotNull("Empty set should not be null", emptySet);
        assertTrue("Empty set should have size 0", emptySet.isEmpty());
    }
}
