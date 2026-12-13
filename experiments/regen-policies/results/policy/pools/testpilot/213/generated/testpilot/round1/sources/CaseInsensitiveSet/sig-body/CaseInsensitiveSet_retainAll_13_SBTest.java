package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Arrays;
import java.util.List;

public class CaseInsensitiveSet_retainAll_13_SBTest {

    @Test
    public void testRetainAll() {
        // Create a case‑insensitive set and populate it with three distinct values
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.add("Apple");
        set.add("Banana");
        set.add("Cherry");

        // Collection to retain – note the different capitalisation
        List<String> retain = Arrays.asList("apple", "BANANA");

        // First retainAll should remove "Cherry" and report a modification
        boolean modified = set.retainAll(retain);
        assertTrue("retainAll should report modification when elements are removed", modified);
        assertEquals("Set should contain exactly two elements after retainAll", 2, set.size());
        assertTrue("Set should still contain 'Apple' (case‑insensitive)", set.contains("APPLE"));
        assertTrue("Set should still contain 'Banana' (case‑insensitive)", set.contains("banana"));
        assertFalse("Set should no longer contain 'Cherry'", set.contains("Cherry"));

        // A second retainAll with the same collection must not modify the set
        boolean modifiedAgain = set.retainAll(retain);
        assertFalse("retainAll should report no modification when set is unchanged", modifiedAgain);
        assertEquals("Set size should remain unchanged after second retainAll", 2, set.size());
    }
}
