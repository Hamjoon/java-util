package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import java.util.Arrays;
import java.util.List;
import static org.junit.Assert.*;

public class CaseInsensitiveSet_addAll_12_STest {

    @Test
    public void testAddAll() {
        // Create a case‑insensitive set and add a couple of initial elements.
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.add("One");
        set.add("Two");

        // Prepare a collection that contains new elements and a duplicate (different case).
        List<String> toAdd = Arrays.asList("three", "ONE", "Four");
        boolean changed = set.addAll(toAdd);

        // The call should report a change and the set should now contain four distinct values.
        assertTrue("addAll should return true when the set is modified", changed);
        assertEquals("Set should contain 4 elements after adding", 4, set.size());
        assertTrue(set.contains("ONE"));   // original element (case‑insensitive)
        assertTrue(set.contains("three")); // newly added element
        assertTrue(set.contains("FOUR"));  // newly added element

        // Adding a collection that only contains duplicates (ignoring case) must not modify the set.
        List<String> duplicatesOnly = Arrays.asList("ONE", "two", "THREE");
        boolean changedAgain = set.addAll(duplicatesOnly);

        assertFalse("addAll should return false when no new elements are added", changedAgain);
        assertEquals("Set size must remain unchanged after adding only duplicates", 4, set.size());
    }
}
