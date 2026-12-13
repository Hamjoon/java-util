package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;

import java.util.Arrays;
import java.util.Collection;
import java.util.List;

import static org.junit.Assert.*;

public class CaseInsensitiveSet_retainAll_13_SDTest {

    @Test
    public void testRetainAll() {
        // Prepare a case‑insensitive set with mixed‑case entries
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.addAll(Arrays.asList("Apple", "Banana", "Cherry"));

        // Collection to retain – contains some of the same elements in different case
        List<String> retain = Arrays.asList("apple", "BANANA", "Durian");

        // First retainAll should remove "Cherry" and return true
        boolean changed = set.retainAll(retain);
        assertTrue("retainAll should report a change when elements are removed", changed);
        assertEquals("Set should contain exactly two elements after retainAll", 2, set.size());
        assertTrue("Set must still contain 'Apple' (case‑insensitive)", set.contains("apple"));
        assertTrue("Set must still contain 'Banana' (case‑insensitive)", set.contains("BANANA"));
        assertFalse("Set must not contain 'Cherry' after retainAll", set.contains("Cherry"));

        // A second retainAll with the same collection should report no change
        boolean secondChange = set.retainAll(retain);
        assertFalse("retainAll should report no change when the set is already consistent", secondChange);
        assertEquals("Set size must remain unchanged after second retainAll", 2, set.size());

        // Verify that passing a null collection throws NullPointerException
        try {
            set.retainAll((Collection<?>) null);
            fail("retainAll(null) must throw NullPointerException");
        } catch (NullPointerException expected) {
            // expected exception
        }
    }
}
