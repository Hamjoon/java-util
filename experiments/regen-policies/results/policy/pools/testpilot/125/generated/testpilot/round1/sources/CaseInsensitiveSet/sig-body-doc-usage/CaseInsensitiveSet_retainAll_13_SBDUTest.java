package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Arrays;
import java.util.Collection;

/**
 * Tests for {@link CaseInsensitiveSet#retainAll(Collection)}.
 */
public class CaseInsensitiveSet_retainAll_13_SBDUTest {

    @Test
    public void testRetainAll() {
        // Create a case‑insensitive set with mixed‑case elements
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.addAll(Arrays.asList("Apple", "Banana", "Cherry"));

        // Retain only a subset, using different case to verify case‑insensitivity
        Collection<String> retain = Arrays.asList("apple", "CHERRY");
        boolean changed = set.retainAll(retain);

        // The set should have changed (Banana removed) and contain only the retained items
        assertTrue("retainAll should report a change", changed);
        assertEquals("Set should contain exactly 2 elements after retainAll", 2, set.size());
        assertTrue("Set should still contain 'Apple' (case‑insensitive)", set.contains("Apple"));
        assertTrue("Set should still contain 'Cherry' (case‑insensitive)", set.contains("Cherry"));
        assertFalse("Set should no longer contain 'Banana'", set.contains("Banana"));

        // Calling retainAll with the same collection again must not change the set
        boolean changedAgain = set.retainAll(retain);
        assertFalse("retainAll should report no change when the set is already a subset", changedAgain);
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
