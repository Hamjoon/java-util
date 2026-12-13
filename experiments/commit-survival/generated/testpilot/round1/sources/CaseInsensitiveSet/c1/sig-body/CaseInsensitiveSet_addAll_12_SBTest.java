package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class CaseInsensitiveSet_addAll_12_SBTest {

    @Test
    public void testAddAll() {
        // Create a case‑insensitive set with a couple of initial values
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.add("One");
        set.add("Two");

        // Prepare a collection that contains new values and a duplicate (different case)
        List<String> toAdd = Arrays.asList("three", "FOUR", "one"); // "one" duplicates "One"

        // First addAll – should add two new elements and return true
        boolean changed = set.addAll(toAdd);
        assertTrue("addAll should report a change when new elements are added", changed);
        assertEquals("Set should contain four distinct elements after first addAll", 4, set.size());
        assertTrue(set.contains("ONE"));   // original element, different case
        assertTrue(set.contains("two"));    // original element, different case
        assertTrue(set.contains("THREE")); // newly added element
        assertTrue(set.contains("four"));  // newly added element

        // Second addAll – collection only contains duplicates (case‑insensitive)
        List<String> dupOnly = Arrays.asList("ONE", "two");
        boolean changedAgain = set.addAll(dupOnly);
        assertFalse("addAll should report no change when only duplicates are added", changedAgain);
        assertEquals("Set size must remain unchanged after adding only duplicates", 4, set.size());
    }
}
