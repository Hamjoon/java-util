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

        // Remove a collection containing strings that differ only by case
        Collection<String> toRemove = Arrays.asList("hello", "WORLD");
        boolean changed = set.removeAll(toRemove);

        // The set should report a change, contain only the untouched element,
        // and treat the removals as case‑insensitive
        assertTrue("removeAll should return true when elements are removed", changed);
        assertEquals("Set should contain exactly one element after removal", 1, set.size());
        assertTrue("Remaining element should be 'Test'", set.contains("Test"));
        assertFalse("Set should no longer contain 'Hello'", set.contains("Hello"));
        assertFalse("Set should no longer contain 'World'", set.contains("World"));

        // Attempt to remove a collection that does not match any element
        Collection<String> nonMatching = Collections.singletonList("nonexistent");
        boolean unchanged = set.removeAll(nonMatching);

        // No change should be reported and the set should stay the same
        assertFalse("removeAll should return false when nothing is removed", unchanged);
        assertEquals("Set size should remain unchanged", 1, set.size());
        assertTrue("Set should still contain 'Test'", set.contains("Test"));

        // Verify that passing a null collection throws NullPointerException
        try {
            set.removeAll(null);
            fail("Expected NullPointerException when collection argument is null");
        } catch (NullPointerException expected) {
            // Expected exception – test passes
        }
    }
}
