package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Arrays;
import java.util.Collections;

public class CompactSet_removeAll_11_SBUTest {

    @Test
    public void testRemoveAll() {
        // Setup a CompactSet with three distinct elements
        CompactSet<String> set = new CompactSet<>();
        set.add("a");
        set.add("b");
        set.add("c");

        // Remove a mix of present and absent elements
        boolean changed = set.removeAll(Arrays.asList("a", "c", "x"));
        assertTrue("removeAll should report a change when elements are removed", changed);
        assertEquals("Set should contain only the element that was not removed", 1, set.size());
        assertTrue("Remaining element should be 'b'", set.contains("b"));
        assertFalse("Element 'a' should have been removed", set.contains("a"));
        assertFalse("Element 'c' should have been removed", set.contains("c"));

        // Attempt to remove elements that are not present
        boolean changed2 = set.removeAll(Collections.singleton("y"));
        assertFalse("removeAll should report no change when nothing is removed", changed2);
        assertEquals("Set size should remain unchanged", 1, set.size());

        // Remove with an empty collection
        boolean changed3 = set.removeAll(Collections.emptyList());
        assertFalse("removeAll should report no change when given an empty collection", changed3);
        assertEquals("Set size should remain unchanged after empty removal", 1, set.size());

        // Verify removal of a null element (CompactSet permits null keys)
        set.add(null);
        assertTrue("Set should contain null after adding it", set.contains(null));
        boolean changed4 = set.removeAll(Collections.singleton(null));
        assertTrue("removeAll should report a change when null is removed", changed4);
        assertFalse("Set should no longer contain null", set.contains(null));
        assertEquals("Only the original 'b' should remain", 1, set.size());
    }
}
