package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class CaseInsensitiveSet_retainAll_13_SBTest {

    @Test
    public void testRetainAll() {
        // Create a case‑insensitive set and add elements with mixed case
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.add("Apple");
        set.add("Banana");
        set.add("Cherry");

        // Verify initial state
        assertEquals(3, set.size());
        assertTrue(set.contains("apple"));
        assertTrue(set.contains("BANANA"));
        assertTrue(set.contains("cHeRrY"));

        // Retain only "banana" (different case) and a non‑present element "date"
        Collection<String> retain = Arrays.asList("banana", "date");
        boolean changed = set.retainAll(retain);

        // The set should have changed: only "Banana" remains
        assertTrue("retainAll should report a change", changed);
        assertEquals(1, set.size());
        assertTrue(set.contains("BANANA"));
        assertFalse(set.contains("Apple"));
        assertFalse(set.contains("Cherry"));

        // Calling retainAll again with a collection that matches the current content
        // should not modify the set and must return false
        boolean changedAgain = set.retainAll(Collections.singletonList("BANANA"));
        assertFalse("retainAll should report no change when set already matches", changedAgain);
        assertEquals(1, set.size());
        assertTrue(set.contains("banana"));
    }
}
