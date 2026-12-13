package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class CaseInsensitiveSet_addAll_12_SBUTest {

    @Test
    public void testAddAll() {
        // Create a case‑insensitive set and seed it with one element
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        assertTrue(set.add("One"));               // first insertion, should modify

        // Prepare a collection that contains:
//  - a duplicate of the existing element but with different case
//  - two new elements
//  - a null element (allowed by the implementation)
        List<String> toAdd = Arrays.asList("ONE", "Two", "three", null);

        // Call addAll and capture the return value
        boolean modified = set.addAll(toAdd);

        // The method should report that the set was modified (new elements added)
        assertTrue("addAll should return true when new elements are added", modified);

        // Verify that the set now contains exactly the expected elements,
        // respecting case‑insensitivity and allowing null.
        assertEquals("Set should contain four distinct entries", 4, set.size());
        assertTrue(set.contains("one"));   // original element, different case
        assertTrue(set.contains("TWO"));   // newly added, different case
        assertTrue(set.contains("THREE")); // newly added, different case
        assertTrue(set.contains(null));    // null should be present

        // Now invoke addAll again with a collection that only contains duplicates
        List<String> duplicatesOnly = Arrays.asList("ONE", "two", "THREE", null);
        boolean modifiedAgain = set.addAll(duplicatesOnly);

        // No new elements are added, so the method must return false
        assertFalse("addAll should return false when no new elements are added", modifiedAgain);

        // The set size must remain unchanged
        assertEquals("Set size must stay the same after adding only duplicates", 4, set.size());
    }
}
