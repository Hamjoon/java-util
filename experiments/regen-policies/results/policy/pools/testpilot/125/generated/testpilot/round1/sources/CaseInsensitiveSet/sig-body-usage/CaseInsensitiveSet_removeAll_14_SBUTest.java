package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class CaseInsensitiveSet_removeAll_14_SBUTest {

    @Test
    public void testRemoveAll() {
        // Create a case‑insensitive set and populate it with mixed‑case values
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.addAll(Arrays.asList("One", "Two", "Three"));

        // Verify initial state
        assertEquals(3, set.size());
        assertTrue(set.contains("one"));
        assertTrue(set.contains("TWO"));
        assertTrue(set.contains("three"));

        // Remove a collection containing elements with different case
        List<String> toRemove = Arrays.asList("ONE", "three");
        boolean modified = set.removeAll(toRemove);

        // The method should report that the set was modified
        assertTrue("removeAll should return true when elements are removed", modified);
        // Only "Two" should remain
        assertEquals(1, set.size());
        assertTrue(set.contains("two"));
        assertFalse(set.contains("one"));
        assertFalse(set.contains("three"));

        // Attempt to remove a collection that does not intersect the set
        List<String> nonExisting = Collections.singletonList("four");
        boolean notModified = set.removeAll(nonExisting);

        // The method should report no modification
        assertFalse("removeAll should return false when nothing is removed", notModified);
        // Set should remain unchanged
        assertEquals(1, set.size());
        assertTrue(set.contains("Two"));
    }
}
