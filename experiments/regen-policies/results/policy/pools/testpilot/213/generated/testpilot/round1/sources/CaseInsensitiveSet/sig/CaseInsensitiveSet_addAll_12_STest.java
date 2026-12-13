package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class CaseInsensitiveSet_addAll_12_STest {

    @Test
    public void testAddAll() {
        // Create a case‑insensitive set and pre‑populate it
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.add("One");
        set.add("Two");

        // Collection to add – contains new values and duplicates with different case
        List<String> toAdd = Arrays.asList("three", "ONE", "Four", "two");
        boolean changed = set.addAll(toAdd);

        // The set should report that it changed (new elements were added)
        assertTrue("addAll should return true when new elements are added", changed);
        // Expected size: original 2 + 2 new distinct values = 4
        assertEquals("Set size should be 4 after adding distinct elements", 4, set.size());

        // Verify that all expected elements are present, regardless of case
        assertTrue(set.contains("one"));
        assertTrue(set.contains("two"));
        assertTrue(set.contains("THREE"));
        assertTrue(set.contains("four"));

        // Adding a collection that only contains duplicates should not change the set
        List<String> dupOnly = Arrays.asList("ONE", "Two");
        boolean changedDup = set.addAll(dupOnly);
        assertFalse("addAll should return false when only duplicates are added", changedDup);
        assertEquals("Set size should remain unchanged after adding only duplicates", 4, set.size());
    }
}
