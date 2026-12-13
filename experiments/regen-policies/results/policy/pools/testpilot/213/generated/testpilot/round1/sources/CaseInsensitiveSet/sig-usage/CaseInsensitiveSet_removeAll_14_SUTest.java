package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;

public class CaseInsensitiveSet_removeAll_14_SUTest {

    @Test
    public void testRemoveAll() {
        // Prepare a case‑insensitive set with mixed‑case entries
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.addAll(Arrays.asList("One", "Two", "Three"));

        // Verify initial state
        assertEquals(3, set.size());
        assertTrue(set.contains("ONE"));
        assertTrue(set.contains("two"));
        assertTrue(set.contains("tHrEe"));

        // Remove a mixture of present and absent elements, using different cases
        Collection<String> toRemove = Arrays.asList("one", "THREE", "four");
        boolean changed = set.removeAll(toRemove);

        // The set should report that it changed and contain only the untouched element
        assertTrue("removeAll should return true when elements are removed", changed);
        assertEquals(1, set.size());
        assertTrue(set.contains("Two"));
        assertFalse(set.contains("One"));
        assertFalse(set.contains("Three"));

        // Attempt to remove elements that are not present – the set must stay unchanged
        Collection<String> absent = Collections.singletonList("nonexistent");
        boolean unchanged = set.removeAll(absent);
        assertFalse("removeAll should return false when no elements are removed", unchanged);
        assertEquals(1, set.size());
        assertTrue(set.contains("Two"));
    }
}
