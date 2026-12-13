package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class CaseInsensitiveSet_addAll_12_SBTest {

    @Test
    public void testAddAll() {
        // Create a case‑insensitive set and populate it with two elements.
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.add("One");
        set.add("Two");

        // Verify initial state.
        assertEquals(2, set.size());
        assertTrue(set.contains("ONE"));
        assertTrue(set.contains("two"));

        // Prepare a collection that contains:
        // - a new element ("three")
        // - a duplicate of an existing element with different case ("ONE")
        // - another new element ("Four")
        Collection<String> toAdd = Arrays.asList("three", "ONE", "Four");

        // Call addAll and capture the return value.
        boolean changed = set.addAll(toAdd);

        // The method should report that the set changed (new elements were added).
        assertTrue("addAll should return true when new elements are added", changed);

        // The set should now contain four distinct case‑insensitive values.
        assertEquals(4, set.size());
        assertTrue(set.contains("one"));
        assertTrue(set.contains("two"));
        assertTrue(set.contains("THREE"));
        assertTrue(set.contains("four"));

        // Now try adding only duplicates (different case) and verify that the set does not change.
        Collection<String> dupOnly = Arrays.asList("ONE", "two");
        boolean changedDup = set.addAll(dupOnly);
        assertFalse("addAll should return false when only duplicates are added", changedDup);
        assertEquals("Set size must remain unchanged after adding only duplicates", 4, set.size());
    }
}
