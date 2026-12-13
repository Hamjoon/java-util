package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class CaseInsensitiveSet_retainAll_13_SBDTest {

    @Test
    public void testRetainAll() {
        // Create a case‑insensitive set and add elements with varying case.
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.add("Apple");
        set.add("Banana");
        set.add("Cherry");
        // Adding a duplicate with different case must not increase the size.
        set.add("apple");
        assertEquals("Set should contain 3 unique elements (case‑insensitive)", 3, set.size());

        // Prepare a collection that retains only "banana" and "CHERRY" (different cases).
        Collection<String> retain = Arrays.asList("banana", "CHERRY");
        boolean changed = set.retainAll(retain);

        // The call must report a change (Apple removed) and keep only the two expected elements.
        assertTrue("retainAll should return true when the set is modified", changed);
        assertTrue("Set should contain 'BANANA' (case‑insensitive)", set.contains("BANANA"));
        assertTrue("Set should contain 'cherry' (case‑insensitive)", set.contains("cherry"));
        assertEquals("Set should now contain exactly 2 elements", 2, set.size());

        // Calling retainAll again with the same collection must not modify the set.
        boolean unchanged = set.retainAll(retain);
        assertFalse("retainAll should return false when the set is not modified", unchanged);
        assertEquals("Set size should remain unchanged", 2, set.size());

        // Verify that a null argument results in NullPointerException.
        try {
            set.retainAll(null);
            fail("Expected NullPointerException when retainAll is called with null");
        } catch (NullPointerException expected) {
            // Expected exception – test passes.
        }
    }
}
