package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class CaseInsensitiveSet_removeAll_14_SBDTest {

    @Test
    public void testRemoveAll() {
        // 1. Prepare a case‑insensitive set with mixed‑case entries
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.add("Apple");
        set.add("Banana");
        assertEquals(2, set.size());
        assertTrue(set.contains("apple"));   // case‑insensitive contains

        // 2. Remove a collection that contains one matching element (different case) and one non‑matching
        Collection<String> toRemove = Arrays.asList("APPLE", "Cherry");
        boolean changed = set.removeAll(toRemove);
        assertTrue("removeAll should report a modification", changed);
        assertEquals(1, set.size());
        assertFalse("Apple should have been removed case‑insensitively", set.contains("Apple"));
        assertTrue("Banana must still be present", set.contains("Banana"));

        // 3. Remove the remaining element using a different case
        changed = set.removeAll(Collections.singletonList("banana"));
        assertTrue("removeAll should report a modification when the last element is removed", changed);
        assertTrue("Set should now be empty", set.isEmpty());

        // 4. Removing an empty collection must not change the set and must return false
        changed = set.removeAll(Collections.emptyList());
        assertFalse("removeAll on an empty collection should return false", changed);
        assertTrue("Set should remain empty", set.isEmpty());

        // 5. Passing null must throw NullPointerException
        try {
            set.removeAll(null);
            fail("removeAll(null) should throw NullPointerException");
        } catch (NullPointerException expected) {
            // expected exception
        }
    }
}
