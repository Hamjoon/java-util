package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class ConcurrentSet_removeAll_14_SBTest {

    @Test
    public void testRemoveAll() {
        // Setup a ConcurrentSet with three distinct elements
        ConcurrentSet<String> set = new ConcurrentSet<>();
        set.add("a");
        set.add("b");
        set.add("c");

        // Remove a mix of present and absent elements
        List<String> toRemove = Arrays.asList("a", "d"); // "d" is not in the set
        boolean modified = set.removeAll(toRemove);
        assertTrue("removeAll should return true when at least one element is removed", modified);
        assertFalse("Element 'a' should have been removed", set.contains("a"));
        assertTrue("Element 'b' should still be present", set.contains("b"));
        assertTrue("Element 'c' should still be present", set.contains("c"));
        assertEquals("Set size should be 2 after removal", 2, set.size());

        // Attempt to remove elements that are not present
        List<String> noMatch = Arrays.asList("x", "y");
        boolean modifiedNoMatch = set.removeAll(noMatch);
        assertFalse("removeAll should return false when no elements are removed", modifiedNoMatch);
        assertEquals("Set size should remain unchanged when nothing is removed", 2, set.size());

        // Remove with an empty collection
        boolean modifiedEmpty = set.removeAll(Collections.emptyList());
        assertFalse("removeAll should return false when given an empty collection", modifiedEmpty);
        assertEquals("Set size should remain unchanged after removing an empty collection", 2, set.size());
    }
}
