package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class CaseInsensitiveSet_retainAll_13_SBTest {

    @Test
    public void testRetainAll() {
        // Create a case‑insensitive set and add three distinct values
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.add("Apple");
        set.add("Banana");
        set.add("Cherry");

        // Verify initial state
        assertEquals(3, set.size());
        assertTrue(set.contains("apple"));
        assertTrue(set.contains("BANANA"));
        assertTrue(set.contains("cHeRrY"));

        // Retain only "apple" and "CHERRY" (different case from what was added)
        Collection<String> retain = Arrays.asList("apple", "CHERRY");
        boolean changed = set.retainAll(retain);

        // The set should have been modified and now contain only the two retained elements
        assertTrue("retainAll should report a change", changed);
        assertEquals(2, set.size());
        assertTrue(set.contains("Apple"));   // original case is preserved
        assertTrue(set.contains("Cherry"));
        assertFalse(set.contains("Banana"));

        // Calling retainAll with a collection that already matches the set should return false
        Collection<String> same = Arrays.asList("APPLE", "cherry");
        boolean unchanged = set.retainAll(same);
        assertFalse("retainAll should report no change when the set already matches", unchanged);
        assertEquals(2, set.size());
    }
}
