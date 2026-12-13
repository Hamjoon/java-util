package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class CompactSet_removeAll_11_SBTest {

    @Test
    public void testRemoveAll() {
        // Create a CompactSet with three elements
        CompactSet<String> set = new CompactSet<>();
        set.add("a");
        set.add("b");
        set.add("c");

        // Attempt to remove a mix of present and absent elements
        List<String> firstRemoval = Arrays.asList("a", "d"); // "d" is not in the set
        boolean changed = set.removeAll(firstRemoval);
        assertTrue("removeAll should report a change when at least one element is removed", changed);
        assertEquals("Set should now contain two elements", 2, set.size());
        assertFalse("Element 'a' should have been removed", set.contains("a"));
        assertTrue("Element 'b' should still be present", set.contains("b"));
        assertTrue("Element 'c' should still be present", set.contains("c"));

        // Remove the remaining elements
        changed = set.removeAll(Arrays.asList("b", "c"));
        assertTrue("removeAll should report a change when elements are removed", changed);
        assertTrue("Set should be empty after removing all elements", set.isEmpty());

        // Removing from an empty set should return false
        changed = set.removeAll(Collections.singleton("x"));
        assertFalse("removeAll should return false when nothing is removed", changed);

        // Passing null should throw NullPointerException (consistent with Collection contract)
        try {
            set.removeAll(null);
            fail("Expected NullPointerException when passing null collection");
        } catch (NullPointerException expected) {
            // Expected exception
        }
    }
}
