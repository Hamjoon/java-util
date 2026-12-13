package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Collection;
import java.util.Arrays;

public class CaseInsensitiveSet_retainAll_13_STest {

    @Test
    public void testRetainAll() {
        // Create a case‑insensitive set and populate it with mixed‑case strings
        CaseInsensitiveSet set = new CaseInsensitiveSet();
        set.add("Apple");
        set.add("Banana");
        set.add("Cherry");

        // Retain only elements that appear (case‑insensitively) in the supplied collection
        Collection<String> retain = Arrays.asList("apple", "Durian");
        boolean changed = set.retainAll(retain);

        // The set should have been modified: only "Apple" remains
        assertTrue("retainAll should return true when the set is modified", changed);
        assertEquals("Set should contain exactly one element after retainAll", 1, set.size());
        assertTrue("Set should still contain 'Apple' (case‑insensitive match)", set.contains("Apple"));
        assertFalse("Set should no longer contain 'Banana'", set.contains("Banana"));
        assertFalse("Set should no longer contain 'Cherry'", set.contains("Cherry"));

        // Calling retainAll again with a collection that matches the current content should not modify the set
        Collection<String> retainAgain = Arrays.asList("APPLE");
        boolean changedAgain = set.retainAll(retainAgain);

        assertFalse("retainAll should return false when the set is not modified", changedAgain);
        assertEquals("Set size should remain unchanged", 1, set.size());
        assertTrue("Set should still contain 'Apple'", set.contains("Apple"));
    }
}
