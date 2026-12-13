package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import java.util.Arrays;
import java.util.Collection;
import static org.junit.Assert.*;

public class CaseInsensitiveSet_retainAll_13_SBDUTest {

    @Test
    public void testRetainAll() {
        // Create a case‑insensitive set and add elements with mixed case
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.add("Apple");
        set.add("Banana");
        set.add("Cherry");

        // Retain only "apple" and "BANANA" (different case from what was added)
        Collection<String> retain = Arrays.asList("apple", "BANANA");
        boolean changed = set.retainAll(retain);

        // The operation should report a modification
        assertTrue("retainAll should return true when the set changes", changed);
        // Only the two matching elements should remain
        assertEquals("Set should contain exactly two elements after retainAll", 2, set.size());
        assertTrue("Set should still contain 'Apple' (original case preserved)", set.contains("Apple"));
        assertTrue("Set should still contain 'Banana' (original case preserved)", set.contains("Banana"));
        assertFalse("Set should no longer contain 'Cherry'", set.contains("Cherry"));

        // Calling retainAll again with the same collection must not modify the set
        boolean changedAgain = set.retainAll(retain);
        assertFalse("retainAll should return false when the set does not change", changedAgain);
        assertEquals("Set size must remain unchanged", 2, set.size());

        // Passing a null collection must throw NullPointerException
        try {
            set.retainAll(null);
            fail("Expected NullPointerException when retainAll is called with null");
        } catch (NullPointerException expected) {
            // expected exception
        }
    }
}
