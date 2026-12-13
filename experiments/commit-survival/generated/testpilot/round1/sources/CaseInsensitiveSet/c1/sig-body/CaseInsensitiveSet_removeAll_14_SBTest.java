package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class CaseInsensitiveSet_removeAll_14_SBTest {

    @Test
    public void testRemoveAll() {
        // Create a case‑insensitive set and populate it with mixed‑case strings
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.add("Apple");
        set.add("Banana");
        set.add("Cherry");

        // Attempt to remove a mixture of present and absent elements, using different cases
        List<String> toRemove = Arrays.asList("apple", "BANANA", "Durian");
        boolean changed = set.removeAll(toRemove);

        // The method should report that the set changed
        assertTrue("removeAll should return true when elements are removed", changed);
        // Only "Cherry" should remain (case‑insensitively)
        assertEquals("Set should contain exactly one element after removal", 1, set.size());
        assertTrue("Remaining element should be 'Cherry' (any case)", set.contains("cherry"));

        // Removing elements that are not present must not change the set and must return false
        List<String> notPresent = Arrays.asList("fig", "grape");
        boolean changed2 = set.removeAll(notPresent);
        assertFalse("removeAll should return false when nothing is removed", changed2);
        assertEquals("Set size should stay unchanged when removing non‑existent elements", 1, set.size());
        assertTrue("Set should still contain 'Cherry'", set.contains("Cherry"));

        // Removing with an empty collection must also return false and leave the set untouched
        boolean changed3 = set.removeAll(Collections.emptyList());
        assertFalse("removeAll should return false when given an empty collection", changed3);
        assertEquals("Set size should remain unchanged after empty removal", 1, set.size());
    }
}
