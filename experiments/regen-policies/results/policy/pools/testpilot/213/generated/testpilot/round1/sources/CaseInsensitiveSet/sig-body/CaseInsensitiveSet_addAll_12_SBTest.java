package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class CaseInsensitiveSet_addAll_12_SBTest {

    @Test
    public void testAddAll() {
        // Create a set and add an initial element (case‑insensitive)
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.add("One");

        // First collection contains a duplicate (different case) and two new values
        List<String> first = Arrays.asList("ONE", "Two", "three");
        boolean firstResult = set.addAll(first);

        // The call should report that the set was modified
        assertTrue("addAll should return true when new elements are added", firstResult);
        // The set should now contain three distinct elements, case‑insensitively
        assertEquals("Set size should be 3 after adding distinct elements", 3, set.size());
        assertTrue(set.contains("one"));
        assertTrue(set.contains("TWO"));
        assertTrue(set.contains("THREE"));

        // Second collection contains only elements already present (different cases)
        List<String> second = Arrays.asList("ONE", "two");
        boolean secondResult = set.addAll(second);

        // No new elements were added, so the result must be false and size unchanged
        assertFalse("addAll should return false when no new elements are added", secondResult);
        assertEquals("Set size should remain 3 after adding only duplicates", 3, set.size());
    }
}
