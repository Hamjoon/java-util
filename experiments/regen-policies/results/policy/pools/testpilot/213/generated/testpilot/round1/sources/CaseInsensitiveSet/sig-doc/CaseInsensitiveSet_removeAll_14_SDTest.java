package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class CaseInsensitiveSet_removeAll_14_SDTest {

    @Test
    public void testRemoveAll() {
        // Create a case‑insensitive set and populate it with mixed‑case strings
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.add("Hello");
        set.add("World");
        set.add("Test");

        // Remove a collection that contains the same strings but with different case
        Collection<String> toRemove = Arrays.asList("hello", "WORLD");
        boolean changed = set.removeAll(toRemove);

        // The set should report a change, contain only the untouched element,
        // and the removal should have been case‑insensitive
        assertTrue("removeAll should return true when the set changes", changed);
        assertEquals("Set should contain only one element after removal", 1, set.size());
        assertTrue("Remaining element should be 'Test'", set.contains("Test"));

        // Attempt to remove elements that are not present – should return false and leave the set unchanged
        Collection<String> notPresent = Arrays.asList("foo", "bar");
        boolean unchanged = set.removeAll(notPresent);
        assertFalse("removeAll should return false when nothing is removed", unchanged);
        assertEquals("Set size should remain unchanged", 1, set.size());
        assertTrue("Set should still contain 'Test'", set.contains("Test"));

        // Verify that passing a null collection throws NullPointerException
        try {
            set.removeAll(null);
            fail("Expected NullPointerException when collection is null");
        } catch (NullPointerException expected) {
            // Expected exception – test passes
        }
    }
}
