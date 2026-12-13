package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class CaseInsensitiveSet_removeAll_14_SBDTest {

    @Test
    public void testRemoveAll() {
        // Create a case‑insensitive set and populate it with mixed‑case strings
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.add("Hello");
        set.add("World");
        set.add("Test");

        // Remove using a collection that contains the same strings in different case
        List<String> toRemove = Arrays.asList("hello", "WORLD");
        boolean changed = set.removeAll(toRemove);

        // The set should report that it was modified
        assertTrue("removeAll should return true when elements are removed", changed);
        // Only "Test" should remain
        assertEquals("Set should contain exactly one element after removal", 1, set.size());
        assertTrue("Set should still contain 'Test'", set.contains("Test"));
        assertFalse("Set should no longer contain 'Hello'", set.contains("Hello"));
        assertFalse("Set should no longer contain 'World'", set.contains("World"));

        // Attempt to remove elements that are not present – should return false and not change the set
        List<String> nonExisting = Collections.singletonList("nonexistent");
        boolean unchanged = set.removeAll(nonExisting);
        assertFalse("removeAll should return false when no elements are removed", unchanged);
        assertEquals("Set size should remain unchanged when nothing is removed", 1, set.size());

        // Verify that passing a null collection throws NullPointerException
        try {
            set.removeAll(null);
            fail("Expected NullPointerException when collection argument is null");
        } catch (NullPointerException expected) {
            // Expected exception – test passes
        }
    }
}
