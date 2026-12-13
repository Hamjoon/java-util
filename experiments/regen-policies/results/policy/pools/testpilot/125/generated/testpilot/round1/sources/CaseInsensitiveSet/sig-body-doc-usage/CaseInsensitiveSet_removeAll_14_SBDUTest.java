package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Arrays;
import java.util.Collection;

public class CaseInsensitiveSet_removeAll_14_SBDUTest {

    @Test
    public void testRemoveAll() {
        // Prepare a case‑insensitive set with mixed‑case entries
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.add("Hello");
        set.add("World");
        set.add("Test");

        // 1. Remove using a collection that contains the same strings with different case
        boolean changed = set.removeAll(Arrays.asList("hello", "WORLD"));
        assertTrue("removeAll should report a change when elements are removed", changed);
        assertEquals("Set should contain only the element that was not removed", 1, set.size());
        assertTrue("Remaining element should be 'Test'", set.contains("Test"));
        assertFalse("Removed element 'hello' should no longer be present", set.contains("hello"));
        assertFalse("Removed element 'WORLD' should no longer be present", set.contains("WORLD"));

        // 2. Attempt to remove an element that is not present – should return false and leave set unchanged
        boolean unchanged = set.removeAll(Arrays.asList("nonexistent"));
        assertFalse("removeAll should return false when nothing is removed", unchanged);
        assertEquals("Set size should stay the same after a no‑op removal", 1, set.size());

        // 3. Remove the last remaining element (case‑insensitively)
        boolean removedLast = set.removeAll(Arrays.asList("test"));
        assertTrue("removeAll should report a change when the last element is removed", removedLast);
        assertTrue("Set should be empty after removing the last element", set.isEmpty());

        // 4. Verify that passing a null collection throws NullPointerException
        try {
            set.removeAll(null);
            fail("Expected NullPointerException when passing null to removeAll");
        } catch (NullPointerException expected) {
            // Expected exception – test passes
        }
    }
}
