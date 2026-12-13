package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;

import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;

import static org.junit.Assert.*;

public class CaseInsensitiveSet_removeAll_14_SUTest {

    @Test
    public void testRemoveAll() {
        // Create a case‑insensitive set and populate it with mixed‑case values
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.addAll(Arrays.asList("One", "Two", "Three"));

        // Attempt to remove a mixture of present and absent elements,
        // using different capitalisations to verify case‑insensitivity.
        Collection<String> toRemove = Arrays.asList("one", "THREE", "four");
        boolean changed = set.removeAll(toRemove);

        // The method should report that the set was modified
        assertTrue("removeAll should return true when elements are removed", changed);
        // Only "Two" should remain
        assertEquals("Set should contain exactly one element after removal", 1, set.size());
        assertTrue("Set should still contain \"Two\"", set.contains("Two"));
        assertFalse("Set should no longer contain \"One\"", set.contains("One"));
        assertFalse("Set should no longer contain \"Three\"", set.contains("Three"));

        // Now try to remove an element that is not present; the set must stay unchanged
        boolean unchanged = set.removeAll(Collections.singleton("five"));
        assertFalse("removeAll should return false when no elements are removed", unchanged);
        assertEquals("Set size should remain unchanged after a no‑op removal", 1, set.size());
        assertTrue("Set should still contain \"Two\" after no‑op removal", set.contains("Two"));
    }
}
